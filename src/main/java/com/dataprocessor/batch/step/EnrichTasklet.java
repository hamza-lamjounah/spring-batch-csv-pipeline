package com.dataprocessor.batch.step;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.data.EnrichedRecord;
import com.dataprocessor.batch.data.EnrichedRecordRepository;
import com.dataprocessor.batch.data.ImportRecord;
import com.dataprocessor.batch.data.ImportRecordRepository;

/**
 * STEP 2 - ENRICHISSEMENT DES DONNEES
 *
 * Concept: Tasklet (contrairement au chunk-oriented du Step 1)
 *   - Un Tasklet execute tout le traitement en une seule methode execute()
 *   - Ideal pour des operations globales : mise a jour, calcul, nettoyage
 *   - Retourne RepeatStatus.FINISHED quand c'est termine
 *
 * Ce step lit toutes les ImportRecord depuis la DB, les enrichit
 * avec des metadata (category, date, statut) et les sauvegarde
 * dans une nouvelle table ENRICHED_RECORD.
 */
@Component
public class EnrichTasklet implements Tasklet {

    private static final Logger LOG = LoggerFactory.getLogger(EnrichTasklet.class);

    @Autowired
    private ImportRecordRepository importRepo;

    @Autowired
    private EnrichedRecordRepository enrichedRepo;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws Exception {

        LOG.info("=== Enrichissement: lecture des enregistrements importes ===");

        List<ImportRecord> records = importRepo.findAll();
        LOG.info("Nombre de records a enrichir: {}", records.size());

        if (records.isEmpty()) {
            LOG.warn("Aucun record a enrichir - step termine");
            return RepeatStatus.FINISHED;
        }

        String dateTraitement = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        int enrichedCount = 0;
        for (ImportRecord record : records) {
            String category = determineCategory(record.getValueVarchar());
            String statut = determineStatut(record.getValueVarchar());

            EnrichedRecord enriched = new EnrichedRecord(
                    record.getCode(),
                    record.getValueVarchar(),
                    category,
                    dateTraitement,
                    statut
            );

            enrichedRepo.save(enriched);
            enrichedCount++;

            if (enrichedCount % 10 == 0) {
                LOG.info("Enrichi: {}/{} records", enrichedCount, records.size());
            }
        }

        LOG.info("=== Enrichissement termine: {} records enrichis ===", enrichedCount);

        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .putInt("enrichedCount", enrichedCount);

        return RepeatStatus.FINISHED;
    }

    private String determineCategory(String value) {
        if (value == null) return "INCONNU";

        String upper = value.toUpperCase();
        if (upper.startsWith("POINT_") || upper.contains("COLLECTE")) {
            return "COLLECTE";
        } else if (upper.startsWith("MUT_") || upper.contains("MUTUALISATION")) {
            return "MUTUALISATION";
        }
        return "STANDARD";
    }

    private String determineStatut(String value) {
        if (value == null || value.isEmpty()) {
            return "INVALIDE";
        }
        if (value.length() > 80) {
            return "LONG";
        }
        if (value.length() < 3) {
            return "COURT";
        }
        return "OK";
    }
}
