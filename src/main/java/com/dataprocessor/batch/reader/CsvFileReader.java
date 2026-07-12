package com.dataprocessor.batch.reader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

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
    private List<String> currentValidLines;
    private List<String> currentBadLines;
    private int currentValidLineIndex;
    private int currentBadLineIndex;
    private String currentFileName;
    private String currentCodeType;
    private boolean fileHasAnyLine;

    public CsvFileReader(
            @Value("${batch.local.import.folder}") String importFolder,
            @Value("${ligne.separator}") String separator) {
        this.separator = separator;
        File dir = new File(importFolder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.files = dir.listFiles(f -> !f.isDirectory()
                && !f.getName().endsWith("_read")
                && f.getName().endsWith(".csv"));
        if (this.files == null) {
            this.files = new File[0];
        }
        this.currentFileIndex = 0;
        this.currentValidLineIndex = 0;
        this.currentBadLineIndex = 0;
    }

    @Override
    public CsvLine read() throws Exception {
        while (currentFileIndex < files.length) {
            if (currentValidLines == null) {
                loadCurrentFile();
            }

            while (currentValidLineIndex < currentValidLines.size()) {
                String value = currentValidLines.get(currentValidLineIndex);
                currentValidLineIndex++;
                return new CsvLine(value, currentCodeType, currentFileName);
            }

            while (currentBadLineIndex < currentBadLines.size()) {
                String badValue = currentBadLines.get(currentBadLineIndex);
                currentBadLineIndex++;
                throw new ValidationException(
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.name(),
                        ErrorCode.FORMAT_LIGNE_INCORRECTE.getMessage(),
                        currentFileName,
                        badValue);
            }

            finalizeCurrentFile();
            currentValidLines = null;
            currentBadLines = null;
            currentFileIndex++;
        }

        return null;
    }

    private void loadCurrentFile() {
        File file = files[currentFileIndex];
        currentFileName = file.getName();
        currentCodeType = resolveCodeType(currentFileName);
        currentValidLines = new ArrayList<>();
        currentBadLines = new ArrayList<>();
        currentValidLineIndex = 0;
        currentBadLineIndex = 0;
        fileHasAnyLine = false;

        if (currentCodeType == null) {
            LOG.warn("Skipping file with invalid name: {}", currentFileName);
            finalizeCurrentFile();
            currentValidLines = new ArrayList<>();
            currentBadLines = new ArrayList<>();
            return;
        }

        List<String> rawLines;
        try {
            rawLines = java.nio.file.Files.readAllLines(
                    file.toPath(), java.nio.charset.Charset.forName("ISO-8859-1"));
        } catch (java.io.IOException e) {
            LOG.error("Cannot read file {}: {}", currentFileName, e.getMessage());
            return;
        }

        for (String rawLine : rawLines) {
            String trimmed = rawLine.trim();

            if (trimmed.startsWith("#")) {
                continue;
            }

            fileHasAnyLine = true;

            if (trimmed.isEmpty()) {
                currentBadLines.add("");
                continue;
            }

            if (!trimmed.endsWith(separator)) {
                currentBadLines.add(trimmed);
                continue;
            }

            String withoutSep = trimmed.substring(0, trimmed.length() - 1);
            if (withoutSep.contains(separator)) {
                currentBadLines.add(trimmed);
                continue;
            }

            String value = withoutSep.trim();
            if (value.isEmpty()) {
                currentBadLines.add(trimmed);
                continue;
            }

            currentValidLines.add(value);
        }

        LOG.info("File {} loaded: {} valid lines, {} bad lines",
                currentFileName, currentValidLines.size(), currentBadLines.size());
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
