package com.warehouse.ops;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class OpsAuditLog {
    private final List<String> lines = new ArrayList<>();

    public void append(String actionType, String details) {
        lines.add(Instant.EPOCH.toEpochMilli() + "|" + actionType + "|" + details);
    }

    public List<String> lines() {
        return Collections.unmodifiableList(lines);
    }

    public String lastLine() {
        if (lines.isEmpty()) {
            throw new IllegalStateException("Audit is empty");
        }
        return lines.get(lines.size() - 1);
    }

    public String removeLast() {
        if (lines.isEmpty()) {
            throw new IllegalStateException("Audit is empty");
        }
        return lines.remove(lines.size() - 1);
    }

    public int size() {
        return lines.size();
    }

    public void clear() {
        lines.clear();
    }
}
