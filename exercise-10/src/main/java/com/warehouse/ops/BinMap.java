package com.warehouse.ops;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class BinMap {
    private final Map<String, Map<String, Integer>> bins = new HashMap<>();

    public void put(BinLocation location, String sku, int quantity) {
        Objects.requireNonNull(location);
        Objects.requireNonNull(sku);
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        Map<String, Integer> contents = bins.computeIfAbsent(location.code(), key -> new HashMap<>());
        if (quantity == 0) {
            contents.remove(sku);
            if (contents.isEmpty()) {
                bins.remove(location.code());
            }
        } else {
            contents.put(sku, quantity);
        }
    }

    public void add(BinLocation location, String sku, int quantity) {
        int current = quantityAt(location, sku);
        put(location, sku, current + quantity);
    }

    public void remove(BinLocation location, String sku, int quantity) {
        int current = quantityAt(location, sku);
        if (current < quantity) {
            throw new IllegalStateException("Bin " + location.code() + " lacks SKU " + sku);
        }
        put(location, sku, current - quantity);
    }

    public int quantityAt(BinLocation location, String sku) {
        Map<String, Integer> contents = bins.get(location.code());
        if (contents == null) {
            return 0;
        }
        return contents.getOrDefault(sku, 0);
    }

    public Map<String, Integer> contentsOf(BinLocation location) {
        Map<String, Integer> contents = bins.get(location.code());
        if (contents == null) {
            return Map.of();
        }
        return Collections.unmodifiableMap(new HashMap<>(contents));
    }

    public Map<String, Map<String, Integer>> snapshot() {
        Map<String, Map<String, Integer>> copy = new HashMap<>();
        for (Map.Entry<String, Map<String, Integer>> entry : bins.entrySet()) {
            copy.put(entry.getKey(), new HashMap<>(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }
}
