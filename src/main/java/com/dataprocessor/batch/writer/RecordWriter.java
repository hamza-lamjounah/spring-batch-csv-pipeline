package com.dataprocessor.batch.writer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.data.ImportRecord;
import com.dataprocessor.batch.data.ImportRecordRepository;
import com.dataprocessor.batch.listener.ProcessingContext;

@Component
public class RecordWriter implements ItemWriter<ImportRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(RecordWriter.class);

    @Autowired
    private ImportRecordRepository dao;

    @Autowired
    private ProcessingContext context;

    @Override
    public void write(Chunk<? extends ImportRecord> chunk) throws Exception {
        LOG.info("Writing chunk of {} items to database", chunk.size());

        dao.saveAll(chunk.getItems());

        for (ImportRecord entity : chunk.getItems()) {
            String line = entity.getValueVarchar() + ";OK";
            if (entity.getCode().contains("COLLECTE")) {
                context.addPcOk(line);
            } else {
                context.addPmOk(line);
            }
        }
    }
}
