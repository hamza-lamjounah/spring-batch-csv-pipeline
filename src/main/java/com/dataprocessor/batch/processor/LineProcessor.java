package com.dataprocessor.batch.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.data.ImportRecord;
import com.dataprocessor.batch.dto.CsvLine;
import com.dataprocessor.batch.service.ErrorCode;

@Component
public class LineProcessor implements ItemProcessor<CsvLine, ImportRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(LineProcessor.class);
    private static final int MAX_VALUE_LENGTH = 100;

    @Override
    public ImportRecord process(CsvLine item) throws Exception {

        if (item.getValue().length() > MAX_VALUE_LENGTH) {
            LOG.warn("Rejected (too long): {} from {}", item.getValue(), item.getSourceFileName());
            throw new ValidationException("VALUE_TOO_LONG",
                    ErrorCode.VALUE_TOO_LONG.getMessage(),
                    item.getSourceFileName(),
                    item.getValue());
        }

        if (item.getValue().isEmpty()) {
            LOG.warn("Rejected (empty): from {}", item.getSourceFileName());
            throw new ValidationException("EMPTY_VALUE",
                    ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                    item.getSourceFileName(),
                    item.getValue());
        }

        LOG.debug("Validated OK: {} -> {}", item.getValue(), item.getCodeType());
        return new ImportRecord(item.getCodeType(), item.getValue(), item.getSourceFileName());
    }
}
