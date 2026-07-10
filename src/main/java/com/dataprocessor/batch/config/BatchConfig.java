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
import com.dataprocessor.batch.processor.LineProcessor;
import com.dataprocessor.batch.reader.CsvFileReader;
import com.dataprocessor.batch.writer.RecordWriter;

@Configuration
@PropertySource("classpath:batch.properties")
public class BatchConfig {

    private final CsvFileReader reader;
    private final LineProcessor processor;
    private final RecordWriter writer;
    private final BatchSkipListener skipListener;
    private final JobCompletionListener jobListener;

    public BatchConfig(CsvFileReader reader,
                       LineProcessor processor,
                       RecordWriter writer,
                       BatchSkipListener skipListener,
                       JobCompletionListener jobListener) {
        this.reader = reader;
        this.processor = processor;
        this.writer = writer;
        this.skipListener = skipListener;
        this.jobListener = jobListener;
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
                .build();
    }
}
