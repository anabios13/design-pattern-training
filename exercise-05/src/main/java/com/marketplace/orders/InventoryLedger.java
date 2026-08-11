package com.marketplace.orders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryLedger {
    private final Map<String, Integer> available = new HashMap<>();
    private final Map<String, Integer> reserved = new HashMap<>();
    private final List<String> releaseLog = new ArrayList<>();
    private final List<String> commitLog = new ArrayList<>();

    public void stock(String sku, int quantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku is required");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be non-negative");
        }
        available.put(sku, quantity);
        reserved.putIfAbsent(sku, 0);
    }

    public int availableOf(String sku) {
        return available.getOrDefault(sku, 0);
    }

    public int reservedOf(String sku) {
        return reserved.getOrDefault(sku, 0);
    }

    public void reserve(String orderId, String sku, int quantity) {
        int free = availableOf(sku);
        if (free < quantity) {
            throw new IllegalStateException("not enough stock for " + sku);
        }
        available.put(sku, free - quantity);
        reserved.put(sku, reservedOf(sku) + quantity);
        releaseLog.add("RESERVED:" + orderId + ":" + sku + ":" + quantity);
    }

    public void releaseReservation(String orderId, String sku, int quantity) {
        int held = reservedOf(sku);
        if (held < quantity) {
            throw new IllegalStateException("cannot release more than reserved for " + sku);
        }
        reserved.put(sku, held - quantity);
        available.put(sku, availableOf(sku) + quantity);
        releaseLog.add("RELEASED:" + orderId + ":" + sku + ":" + quantity);
    }

    public void commitReservation(String orderId, String sku, int quantity) {
        int held = reservedOf(sku);
        if (held < quantity) {
            throw new IllegalStateException("cannot commit more than reserved for " + sku);
        }
        reserved.put(sku, held - quantity);
        commitLog.add("COMMITTED:" + orderId + ":" + sku + ":" + quantity);
    }

    public List<String> getReleaseLog() {
        return Collections.unmodifiableList(releaseLog);
    }

    public List<String> getCommitLog() {
        return Collections.unmodifiableList(commitLog);
    }

    public void clearLogs() {
        releaseLog.clear();
        commitLog.clear();
    }
}
