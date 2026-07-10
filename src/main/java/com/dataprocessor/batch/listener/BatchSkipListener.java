package com.dataprocessor.batch.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.data.ImportRecord;
import com.dataprocessor.batch.dto.CsvLine;
import com.dataprocessor.batch.processor.ValidationException;
import com.dataprocessor.batch.service.ErrorCode;

@Component
public class BatchSkipListener implements SkipListener<CsvLine, ImportRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(BatchSkipListener.class);

    @Autowired
    private ProcessingContext context;

    @Override
    public void onSkipInRead(Throwable t) {
        LOG.warn("Skipped in READ: {}", t.getMessage());

        if (t instanceof ValidationException) {
            ValidationException ex = (ValidationException) t;
            String sourceFile = ex.getSourceFileName();
            if (sourceFile == null) {
                return;
            }

            String errorCode = ex.getErrorCode();
            String message;
            try {
                ErrorCode ec = ErrorCode.valueOf(errorCode);
                message = ec.getMessage();
            } catch (IllegalArgumentException e) {
                message = errorCode;
            }

            String targetList = sourceFile.startsWith("PC") ? "PC" : "PM";
            String rawValue = ex.getRawValue();
            String line = (rawValue != null ? rawValue : sourceFile) + ";" + message;

            if ("PC".equals(targetList)) {
                context.addPcKo(line);
            } else {
                context.addPmKo(line);
            }
        }
    }

    @Override
    public void onSkipInProcess(CsvLine item, Throwable t) {
        String errorCode;
        String message;

        if (t instanceof ValidationException) {
            ValidationException ex = (ValidationException) t;
            errorCode = ex.getErrorCode();
            message = ex.getMessage();
        } else {
            errorCode = "PROCESS_ERROR";
            message = t.getMessage() != null ? t.getMessage() : "Erreur de traitement";
        }

        LOG.warn("Skipped in PROCESS: {} | value={} | file={}",
                errorCode, item.getValue(), item.getSourceFileName());

        String targetList = item.getSourceFileName().startsWith("PC") ? "PC" : "PM";
        String line = item.getValue() + ";" + message;

        if ("PC".equals(targetList)) {
            context.addPcKo(line);
        } else {
            context.addPmKo(line);
        }
    }

    @Override
    public void onSkipInWrite(ImportRecord item, Throwable t) {
        LOG.warn("Skipped in WRITE: {} | value={} | error={}",
                item.getCode(), item.getValueVarchar(), t.getMessage());

        String targetList = item.getCode().contains("COLLECTE") ? "PC" : "PM";
        String line = item.getValueVarchar() + ";" + ErrorCode.DATABASE_ERROR.getMessage();

        if ("PC".equals(targetList)) {
            context.addPcKo(line);
        } else {
            context.addPmKo(line);
        }
    }
}
