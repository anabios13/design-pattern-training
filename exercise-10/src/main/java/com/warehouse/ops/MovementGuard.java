package com.warehouse.ops;

import java.util.HashSet;
import java.util.Set;

public final class MovementGuard {
    private final Set<String> allowedSkus = new HashSet<>();

    public void allowSku(String sku) {
        allowedSkus.add(sku);
    }

    public void validateSku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (!allowedSkus.isEmpty() && !allowedSkus.contains(sku)) {
            throw new IllegalArgumentException("SKU not allowed: " + sku);
        }
    }
}
