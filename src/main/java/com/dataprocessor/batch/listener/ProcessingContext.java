package com.dataprocessor.batch.listener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class ProcessingContext {

    private final Map<String, List<String>> okByFile = new LinkedHashMap<>();
    private final Map<String, List<String>> koByFile = new LinkedHashMap<>();

    public void addOk(String fileName, String line) {
        okByFile.computeIfAbsent(fileName, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(line);
    }

    public void addKo(String fileName, String line) {
        koByFile.computeIfAbsent(fileName, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(line);
    }

    public List<String> getOk(String fileName) {
        List<String> list = okByFile.get(fileName);
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public List<String> getKo(String fileName) {
        List<String> list = koByFile.get(fileName);
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public Set<String> getAllFileNames() {
        return okByFile.keySet();
    }

    public int getOkCount(String fileName) {
        List<String> list = okByFile.get(fileName);
        return list != null ? list.size() : 0;
    }

    public int getKoCount(String fileName) {
        List<String> list = koByFile.get(fileName);
        return list != null ? list.size() : 0;
    }
}
