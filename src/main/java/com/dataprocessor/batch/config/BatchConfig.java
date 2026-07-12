package com.dataprocessor.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.PlatformTransactionManager;

import com.dataprocessor.batch.data.ImportRecord;
import com.dataprocessor.batch.dto.CsvLine;
import com.dataprocessor.batch.listener.BatchSkipListener;
import com.dataprocessor.batch.listener.JobCompletionListener;
import com.dataprocessor.batch.listener.LoggingStepListener;
import com.dataprocessor.batch.processor.LineProcessor;
import com.dataprocessor.batch.reader.CsvFileReader;
import com.dataprocessor.batch.step.CleanupTasklet;
import com.dataprocessor.batch.step.EnrichTasklet;
import com.dataprocessor.batch.step.ReportTasklet;
import com.dataprocessor.batch.writer.RecordWriter;

@Configuration
@PropertySource("classpath:batch.properties")
public class BatchConfig {

    private final CsvFileReader reader;
    private final LineProcessor processor;
    private final RecordWriter writer;
    private final BatchSkipListener skipListener;
    private final JobCompletionListener jobListener;
    private final LoggingStepListener stepListener;
    private final EnrichTasklet enrichTasklet;
    private final ReportTasklet reportTasklet;
    private final CleanupTasklet cleanupTasklet;

    public BatchConfig(CsvFileReader reader,
                       LineProcessor processor,
                       RecordWriter writer,
                       BatchSkipListener skipListener,
                       JobCompletionListener jobListener,
                       LoggingStepListener stepListener,
                       EnrichTasklet enrichTasklet,
                       ReportTasklet reportTasklet,
                       CleanupTasklet cleanupTasklet) {
        this.reader = reader;
        this.processor = processor;
        this.writer = writer;
        this.skipListener = skipListener;
        this.jobListener = jobListener;
        this.stepListener = stepListener;
        this.enrichTasklet = enrichTasklet;
        this.reportTasklet = reportTasklet;
        this.cleanupTasklet = cleanupTasklet;
    }

    @Bean
    public JobRepository jobRepository() {
        return new ResourcelessJobRepository();
    }

    @Bean
    public JobLauncher jobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.afterPropertiesSet();
        return launcher;
    }

    /**
     * JOB: dataImportJob
     *
     * Flow: importStep --> enrichStep --> reportStep --> cleanupStep
     *
     * Concept: Flow conditionnel avec .on("COMPLETED").to(nextStep)
     *   - Chaque step est execute sequentiellement
     *   - Si un step echoue, le job s'arrete
     *   - Les steps se transmettent des donnees via l'ExecutionContext
     */
    @Bean
    public Job dataImportJob(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new JobBuilder("dataImportJob", jobRepository)
                .incrementer(new org.springframework.batch.core.launch.support.RunIdIncrementer())
                .listener(jobListener)
                .start(importStep(jobRepository, transactionManager))
                    .on("COMPLETED").to(enrichStep(jobRepository, transactionManager))
                    .from(importStep(jobRepository, transactionManager))
                    .on("FAILED").fail()
                .from(enrichStep(jobRepository, transactionManager))
                    .on("COMPLETED").to(reportStep(jobRepository, transactionManager))
                    .from(enrichStep(jobRepository, transactionManager))
                    .on("FAILED").fail()
                .from(reportStep(jobRepository, transactionManager))
                    .on("COMPLETED").to(cleanupStep(jobRepository, transactionManager))
                    .from(reportStep(jobRepository, transactionManager))
                    .on("FAILED").fail()
                .from(cleanupStep(jobRepository, transactionManager))
                    .on("COMPLETED").end()
                    .from(cleanupStep(jobRepository, transactionManager))
                    .on("FAILED").fail()
                .end()
                .build();
    }

    /**
     * STEP 1: importStep (Chunk-oriented)
     *
     * Concept: Chunk processing
     *   - Reader: lit les fichiers CSV ligne par ligne
     *   - Processor: valide et transforme chaque ligne
     *   - Writer: ecrit un chunk de 10 items en base
     *   - Skip: tolere jusqu'a 100 erreurs
     */
    @Bean
    public Step importStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("importStep", jobRepository)
                .<CsvLine, ImportRecord>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(100)
                .listener(skipListener)
                .listener(stepListener)
                .build();
    }

    /**
     * STEP 2: enrichStep (Tasklet)
     *
     * Concept: Tasklet
     *   - Execute tout en une seule methode
     *   - Lit les records importes depuis la DB
     *   - Les enrichit avec des metadata
     *   - Stocke les resultats dans une nouvelle table
     */
    @Bean
    public Step enrichStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("enrichStep", jobRepository)
                .tasklet(enrichTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }

    /**
     * STEP 3: reportStep (Tasklet)
     *
     * Concept: Tasklet + ecriture fichier
     *   - Genere un rapport de synthese
     *   - Utilise l'ExecutionContext pour lire les resultats des steps precedents
     *   - Ecrit le rapport dans WORK/OUT/
     */
    @Bean
    public Step reportStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("reportStep", jobRepository)
                .tasklet(reportTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }

    /**
     * STEP 4: cleanupStep (Tasklet)
     *
     * Concept: Tasklet final + resume
     *   - Affiche le resume complet du traitement
     *   - Lit les compteurs depuis le JobExecutionContext
     *   - Derniere etape du pipeline
     */
    @Bean
    public Step cleanupStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("cleanupStep", jobRepository)
                .tasklet(cleanupTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }
}
