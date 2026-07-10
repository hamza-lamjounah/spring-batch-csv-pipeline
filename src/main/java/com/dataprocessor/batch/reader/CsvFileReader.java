package com.dataprocessor.batch.reader;

import java.io.File;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.dataprocessor.batch.dto.CsvLine;
import com.dataprocessor.batch.processor.ValidationException;
import com.dataprocessor.batch.service.ErrorCode;

@Component
public class CsvFileReader implements ItemReader<CsvLine> {

    private static final Logger LOG = LoggerFactory.getLogger(CsvFileReader.class);

    private static final String PREFIX_PC = "PC";
    private static final String PREFIX_PM = "PM";
    private static final String CODE_PC = "LIST_POINT_COLLECTE";
    private static final String CODE_PM = "LIST_POINT_MUTUALISATION";

    private final String separator;
    private File[] files;
    private int currentFileIndex;
    private java.util.List<String> currentValidLines;
    private int currentLineIndex;
    private String currentFileName;
    private String currentCodeType;
    private boolean fileHasBadLines;
    private boolean fileHasAnyLine;

    public CsvFileReader(
            @Value("${batch.local.import.folder}") String importFolder,
            @Value("${ligne.separator}") String separator) {
        this.separator = separator;
        File dir = new File(importFolder);
        if (dir.exists() && dir.isDirectory()) {
            this.files = dir.listFiles(f -> !f.isDirectory()
                    && !f.getName().endsWith("_read")
                    && f.getName().endsWith(".csv"));
        } else {
            this.files = new File[0];
        }
        if (this.files == null) {
            this.files = new File[0];
        }
        this.currentFileIndex = 0;
        this.currentLineIndex = 0;
    }

    @Override
    public CsvLine read() throws Exception {
        while (currentFileIndex < files.length) {
            if (currentValidLines == null) {
                loadCurrentFile();
            }

            while (currentLineIndex < currentValidLines.size()) {
                String value = currentValidLines.get(currentLineIndex);
                currentLineIndex++;
                return new CsvLine(value, currentCodeType, currentFileName);
            }

            finalizeCurrentFile();
            currentValidLines = null;
            currentFileIndex++;
        }

        return null;
    }

    private void loadCurrentFile() throws Exception {
        File file = files[currentFileIndex];
        currentFileName = file.getName();
        currentCodeType = resolveCodeType(currentFileName);
        currentValidLines = new ArrayList<>();
        currentLineIndex = 0;
        fileHasBadLines = false;
        fileHasAnyLine = false;

        if (currentCodeType == null) {
            LOG.warn("Skipping file with invalid name: {}", currentFileName);
            finalizeCurrentFile();
            currentValidLines = new ArrayList<>();
            return;
        }

        java.util.List<String> rawLines = java.nio.file.Files.readAllLines(
                file.toPath(), java.nio.charset.Charset.forName("ISO-8859-1"));

        for (String rawLine : rawLines) {
            String trimmed = rawLine.trim();

            if (trimmed.startsWith("#")) {
                continue;
            }

            if (trimmed.isEmpty()) {
                fileHasAnyLine = true;
                fileHasBadLines = true;
                throw new ValidationException(
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.name(),
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                        currentFileName,
                        "");
            }

            fileHasAnyLine = true;

            if (!trimmed.endsWith(separator)) {
                fileHasBadLines = true;
                throw new ValidationException(
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.name(),
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                        currentFileName,
                        trimmed);
            }

            String withoutSep = trimmed.substring(0, trimmed.length() - 1);
            if (withoutSep.contains(separator)) {
                fileHasBadLines = true;
                throw new ValidationException(
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.name(),
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                        currentFileName,
                        trimmed);
            }

            String value = withoutSep.trim();
            if (value.isEmpty()) {
                fileHasBadLines = true;
                throw new ValidationException(
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.name(),
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                        currentFileName,
                        trimmed);
            }

            currentValidLines.add(value);
        }
    }

    private void finalizeCurrentFile() {
        if (!fileHasAnyLine && currentCodeType != null) {
            try {
                throw new ValidationException(
                        ErrorCode.FORMAT_FICHIER_INCORRECTE.name(),
                        ErrorCode.FORMAT_FICHIER_INCORRECTE.getMessage(),
                        currentFileName,
                        currentFileName);
            } catch (ValidationException e) {
                LOG.warn("Empty file detected: {}", currentFileName);
            }
        }
    }

    private String resolveCodeType(String fileName) {
        if (fileName.startsWith(PREFIX_PC)) {
            return CODE_PC;
        } else if (fileName.startsWith(PREFIX_PM)) {
            return CODE_PM;
        }
        return null;
    }

    public File[] getFiles() {
        return files;
    }
}
