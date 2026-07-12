package com.dataprocessor.batch.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FileHelperService {

    private static final Logger LOG = LoggerFactory.getLogger(FileHelperService.class);
    private static final Charset ENCODING = Charset.forName("ISO-8859-1");

    public void exportFile(List<String> lines, File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        if (file.exists()) {
            file.delete();
        }
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), ENCODING))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            LOG.error("Cannot write file {}: {}", file.getName(), e.getMessage());
        }
    }
}
