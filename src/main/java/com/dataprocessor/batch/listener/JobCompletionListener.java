package com.dataprocessor.batch.listener;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.service.FileHelperService;

@Component
public class JobCompletionListener implements JobExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(JobCompletionListener.class);

    @Autowired
    private FileHelperService fileHelperService;

    @Autowired
    private ProcessingContext context;

    @Value("${batch.local.export.result.folder}")
    private String exportResultFolder;

    @Value("${batch.local.import.folder}")
    private String importFolder;

    @Value("${batch.local.archive.folder}")
    private String archiveFolder;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        LOG.info("========================================");
        LOG.info("Job started: dataImportJob");
        LOG.info("========================================");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        LOG.info("========================================");
        LOG.info("Job finished with status: {}", jobExecution.getStatus());

        String dateStr = new SimpleDateFormat("ddMMyyyy_HHmm").format(new Date());

        for (String fileName : context.getAllFileNames()) {
            String baseName = fileName.replace(".csv", "");

            List<String> okLines = context.getOk(fileName);
            List<String> koLines = context.getKo(fileName);

            writeFile(baseName + "_RESULTAT_" + dateStr + ".csv", okLines);
            writeFile(baseName + "_REJ_" + dateStr + ".csv", koLines);

            LOG.info("{} -> OK: {} | KO: {}", fileName, okLines.size(), koLines.size());
        }

        LOG.info("========================================");

        archiveInputFiles();
    }

    private void writeFile(String outputFileName, List<String> lines) {
        File out = new File(exportResultFolder + outputFileName);
        fileHelperService.exportFile(lines != null ? lines : new java.util.ArrayList<>(), out);
        LOG.info("Written: {}", out.getAbsolutePath());
    }

    private void archiveInputFiles() {
        File inDir = new File(importFolder);
        if (!inDir.exists() || !inDir.isDirectory()) {
            return;
        }

        File archiveDir = new File(archiveFolder);
        if (!archiveDir.exists()) {
            archiveDir.mkdirs();
        }

        File[] csvFiles = inDir.listFiles(f -> f.isFile() && f.getName().endsWith(".csv"));
        if (csvFiles == null) {
            return;
        }

        for (File file : csvFiles) {
            try {
                Files.move(file.toPath(),
                        new File(archiveFolder + file.getName()).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
                LOG.info("Archived: {} -> {}", file.getName(), archiveFolder);
            } catch (Exception e) {
                LOG.warn("Failed to archive file: {}", file.getName(), e);
            }
        }
    }
}
