package com.ftth.batch.writer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ftth.batch.data.FtthPoint;
import com.ftth.batch.data.FtthPointRepository;
import com.ftth.batch.listener.ProcessingContext;

@Component
public class FtthPointWriter implements ItemWriter<FtthPoint> {

    private static final Logger LOG = LoggerFactory.getLogger(FtthPointWriter.class);

    @Autowired
    private FtthPointRepository dao;

    @Autowired
    private ProcessingContext context;

    @Override
    public void write(Chunk<? extends FtthPoint> chunk) throws Exception {
        LOG.info("Writing chunk of {} items to database", chunk.size());

        dao.saveAll(chunk.getItems());

        for (FtthPoint entity : chunk.getItems()) {
            String line = entity.getValueVarchar() + ";OK";
            if (entity.getCode().contains("COLLECTE")) {
                context.addPcOk(line);
            } else {
                context.addPmOk(line);
            }
        }
    }
}
