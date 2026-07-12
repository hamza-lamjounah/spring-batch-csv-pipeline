package com.dataprocessor.batch.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class LoggingStepListener implements StepExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingStepListener.class);

    @Override
    public void beforeStep(StepExecution stepExecution) {
        LOG.info("====== DEBUT STEP: {} ======", stepExecution.getStepName());
        LOG.info("Job ID: {} | Step ID: {}",
                stepExecution.getJobExecution().getId(),
                stepExecution.getId());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        LOG.info("====== FIN STEP: {} ======", stepExecution.getStepName());
        LOG.info("Status: {} | Read: {} | Written: {} | Skipped: {}",
                stepExecution.getStatus(),
                stepExecution.getReadCount(),
                stepExecution.getWriteCount(),
                stepExecution.getSkipCount());

        stepExecution.getExecutionContext().putString(
                stepExecution.getStepName() + "_STATUS",
                stepExecution.getStatus().name());

        return stepExecution.getExitStatus();
    }
}
