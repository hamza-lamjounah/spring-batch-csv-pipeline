package com.ftth.batch.config;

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

import com.ftth.batch.data.FtthPoint;
import com.ftth.batch.dto.FtthLine;
import com.ftth.batch.listener.FtthSkipListener;
import com.ftth.batch.listener.JobCompletionListener;
import com.ftth.batch.processor.FtthLineProcessor;
import com.ftth.batch.reader.FtthFileReader;
import com.ftth.batch.writer.FtthPointWriter;

@Configuration
@PropertySource("classpath:batch.properties")
public class BatchConfig {

    private final FtthFileReader reader;
    private final FtthLineProcessor processor;
    private final FtthPointWriter writer;
    private final FtthSkipListener skipListener;
    private final JobCompletionListener jobListener;

    public BatchConfig(FtthFileReader reader,
                       FtthLineProcessor processor,
                       FtthPointWriter writer,
                       FtthSkipListener skipListener,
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
    public Job ftthPointImportJob(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new JobBuilder("ftthPointImportJob", jobRepository)
                .incrementer(new org.springframework.batch.core.launch.support.RunIdIncrementer())
                .listener(jobListener)
                .start(ftthStep(jobRepository, transactionManager))
                .build();
    }

    @Bean
    public Step ftthStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("importFtthPointStep", jobRepository)
                .<FtthLine, FtthPoint>chunk(10, transactionManager)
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
