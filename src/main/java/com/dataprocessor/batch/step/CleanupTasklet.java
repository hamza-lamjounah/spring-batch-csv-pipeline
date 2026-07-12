package com.dataprocessor.batch.step;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.data.EnrichedRecordRepository;
import com.dataprocessor.batch.data.ImportRecordRepository;

/**
 * STEP 4 - NETTOYAGE ET ARCHIVAGE FINAL
 *
 * Concept: Tasklet + JobExecutionContext
 *   - Lit les valeurs depuis le JobExecutionContext (passees par les steps precedents)
 *   - Effectue le nettoyage final (suppression des donnees temporaires si besoin)
 *   - Affiche un resume complet du traitement
 *   - Demonstre comment传递 des donnees entre steps via l'ExecutionContext
 */
@Component
public class CleanupTasklet implements Tasklet {

    private static final Logger LOG = LoggerFactory.getLogger(CleanupTasklet.class);

    @Autowired
    private ImportRecordRepository importRepo;

    @Autowired
    private EnrichedRecordRepository enrichedRepo;

    @Value("${batch.local.archive.folder}")
    private String archiveFolder;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws Exception {

        LOG.info("=== Nettoyage final ===");

        var jobContext = chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext();

        int enrichedCount = jobContext.containsKey("enrichedCount")
                ? jobContext.getInt("enrichedCount") : 0;
        String reportFile = jobContext.containsKey("reportFile")
                ? jobContext.getString("reportFile") : "N/A";

        LOG.info("--- RESUME DU TRAITEMENT ---");
        LOG.info("Records enrichis par le Step 2: {}", enrichedCount);
        LOG.info("Rapport genere par le Step 3: {}", reportFile);

        File archiveDir = new File(archiveFolder);
        if (archiveDir.exists()) {
            File[] archived = archiveDir.listFiles();
            int archivedCount = (archived != null) ? archived.length : 0;
            LOG.info("Fichiers archives dans {}: {}", archiveFolder, archivedCount);
        }

        long totalImported = importRepo.count();
        long totalEnriched = enrichedRepo.count();
        LOG.info("Records en base IMPORT_RECORD: {}", totalImported);
        LOG.info("Records en base ENRICHED_RECORD: {}", totalEnriched);

        LOG.info("------------------------------");
        LOG.info("Traitement termine avec succes!");
        LOG.info("Date de fin: {}",
                new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
        LOG.info("------------------------------");

        return RepeatStatus.FINISHED;
    }
}
