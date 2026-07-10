package com.dataprocessor.batch.listener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class ProcessingContext {

    private final List<String> pcOk = Collections.synchronizedList(new ArrayList<>());
    private final List<String> pcKo = Collections.synchronizedList(new ArrayList<>());
    private final List<String> pmOk = Collections.synchronizedList(new ArrayList<>());
    private final List<String> pmKo = Collections.synchronizedList(new ArrayList<>());

    public void addPcOk(String line) { pcOk.add(line); }
    public void addPcKo(String line) { pcKo.add(line); }
    public void addPmOk(String line) { pmOk.add(line); }
    public void addPmKo(String line) { pmKo.add(line); }

    public List<String> getPcOk() { return new ArrayList<>(pcOk); }
    public List<String> getPcKo() { return new ArrayList<>(pcKo); }
    public List<String> getPmOk() { return new ArrayList<>(pmOk); }
    public List<String> getPmKo() { return new ArrayList<>(pmKo); }
}
