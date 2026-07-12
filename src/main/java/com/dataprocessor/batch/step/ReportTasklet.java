package com.dataprocessor.batch.step;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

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
import com.dataprocessor.batch.listener.ProcessingContext;
import com.dataprocessor.batch.service.FileHelperService;

@Component
public class ReportTasklet implements Tasklet {

    private static final Logger LOG = LoggerFactory.getLogger(ReportTasklet.class);

    @Autowired
    private ImportRecordRepository importRepo;

    @Autowired
    private EnrichedRecordRepository enrichedRepo;

    @Autowired
    private ProcessingContext processingContext;

    @Autowired
    private FileHelperService fileHelperService;

    @Value("${batch.local.export.result.folder}")
    private String exportFolder;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws Exception {

        LOG.info("=== Generation du rapport ===");

        long totalImported = importRepo.count();
        long totalEnriched = enrichedRepo.count();
        long pcEnriched = enrichedRepo.countByCode("LIST_POINT_COLLECTE");
        long pmEnriched = enrichedRepo.countByCode("LIST_POINT_MUTUALISATION");
        long okStatut = enrichedRepo.countByStatut("OK");
        long courtStatut = enrichedRepo.countByStatut("COURT");
        long longStatut = enrichedRepo.countByStatut("LONG");

        Set<String> allFiles = processingContext.getAllFileNames();
        int totalOk = 0;
        int totalKo = 0;

        List<String> report = new ArrayList<>();
        report.add("============================================================");
        report.add("  RAPPORT DE TRAITEMENT - CSV BATCH PROCESSOR");
        report.add("============================================================");
        report.add("  Date: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
        report.add("------------------------------------------------------------");
        report.add("");
        report.add("  [IMPORT]");
        report.add("  Total records importes:    " + totalImported);
        report.add("  Fichiers traites:          " + allFiles.size());
        report.add("");
        report.add("  [ENRICHISSEMENT]");
        report.add("  Total records enrichis:    " + totalEnriched);
        report.add("  PC enrichis:               " + pcEnriched);
        report.add("  PM enrichis:               " + pmEnriched);
        report.add("");
        report.add("  [CATEGORIES]");
        report.add("  Statut OK:                 " + okStatut);
        report.add("  Statut COURT:              " + courtStatut);
        report.add("  Statut LONG:               " + longStatut);
        report.add("");

        for (String fileName : allFiles) {
            int fileOk = processingContext.getOkCount(fileName);
            int fileKo = processingContext.getKoCount(fileName);
            totalOk += fileOk;
            totalKo += fileKo;

            report.add("  [" + fileName + "] OK: " + fileOk + " | KO: " + fileKo);

            List<String> koLines = processingContext.getKo(fileName);
            if (!koLines.isEmpty()) {
                for (String rej : koLines) {
                    report.add("    - " + rej);
                }
            }
            report.add("");
        }

        report.add("  [TOTAL]");
        report.add("  Total OK:  " + totalOk);
        report.add("  Total KO:  " + totalKo);
        report.add("");
        report.add("============================================================");
        report.add("  FIN DU RAPPORT");
        report.add("============================================================");

        String dateStr = new SimpleDateFormat("ddMMyyyy_HHmm").format(new Date());
        File reportFile = new File(exportFolder + "RAPPORT_" + dateStr + ".txt");
        fileHelperService.exportFile(report, reportFile);

        LOG.info("Rapport genere: {}", reportFile.getAbsolutePath());
        LOG.info("=== Rapport termine ===");

        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .putString("reportFile", reportFile.getAbsolutePath());

        return RepeatStatus.FINISHED;
    }
}
