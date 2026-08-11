package com.warehouse.ops;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class StockLedger {
    private final Map<String, Integer> quantityBySku = new HashMap<>();

    public void increase(String sku, int quantity) {
        requirePositive(quantity);
        quantityBySku.merge(sku, quantity, Integer::sum);
    }

    public void decrease(String sku, int quantity) {
        requirePositive(quantity);
        int current = quantityBySku.getOrDefault(sku, 0);
        if (current < quantity) {
            throw new IllegalStateException("Insufficient stock for SKU " + sku);
        }
        int next = current - quantity;
        if (next == 0) {
            quantityBySku.remove(sku);
        } else {
            quantityBySku.put(sku, next);
        }
    }

    public void setExact(String sku, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (quantity == 0) {
            quantityBySku.remove(sku);
        } else {
            quantityBySku.put(sku, quantity);
        }
    }

    public int quantityOf(String sku) {
        return quantityBySku.getOrDefault(sku, 0);
    }

    public Map<String, Integer> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(quantityBySku));
    }

    private void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}
