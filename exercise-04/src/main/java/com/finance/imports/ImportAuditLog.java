package com.finance.imports;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImportAuditLog {

    private final List<String> entries = new ArrayList<>();

    public void record(String message) {
        entries.add(message);
    }

    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }

    public void clear() {
        entries.clear();
    }
}
