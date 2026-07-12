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

    @Bean
    public Step enrichStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("enrichStep", jobRepository)
                .tasklet(enrichTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }

    @Bean
    public Step reportStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("reportStep", jobRepository)
                .tasklet(reportTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }

    @Bean
    public Step cleanupStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("cleanupStep", jobRepository)
                .tasklet(cleanupTasklet, transactionManager)
                .listener(stepListener)
                .build();
    }
}
