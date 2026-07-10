package com.ftth.batch.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.ftth.batch.data.FtthPoint;
import com.ftth.batch.dto.FtthLine;
import com.ftth.batch.service.ErrorCode;

@Component
public class FtthLineProcessor implements ItemProcessor<FtthLine, FtthPoint> {

    private static final Logger LOG = LoggerFactory.getLogger(FtthLineProcessor.class);
    private static final int MAX_VALUE_LENGTH = 100;

    @Override
    public FtthPoint process(FtthLine item) throws Exception {

        if (item.getValue().length() > MAX_VALUE_LENGTH) {
            LOG.warn("Rejected (too long): {} from {}", item.getValue(), item.getSourceFileName());
            throw new FtthValidationException("VALUE_TOO_LONG",
                    ErrorCode.VALUE_TOO_LONG.getMessage(),
                    item.getSourceFileName(),
                    item.getValue());
        }

        if (item.getValue().isEmpty()) {
            LOG.warn("Rejected (empty): from {}", item.getSourceFileName());
            throw new FtthValidationException("EMPTY_VALUE",
                    ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                    item.getSourceFileName(),
                    item.getValue());
        }

        LOG.debug("Validated OK: {} -> {}", item.getValue(), item.getCodeType());
        return new FtthPoint(item.getCodeType(), item.getValue());
    }
}
