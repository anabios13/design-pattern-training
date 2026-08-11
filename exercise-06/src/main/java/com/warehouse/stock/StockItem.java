package com.warehouse.stock;

public class StockItem {
    private final String sku;
    private final String name;
    private int quantityOnHand;
    private final int reorderThreshold;
    private final int reorderQuantity;

    public StockItem(String sku, String name, int quantityOnHand, int reorderThreshold, int reorderQuantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (quantityOnHand < 0) {
            throw new IllegalArgumentException("quantityOnHand must be non-negative");
        }
        if (reorderThreshold < 0 || reorderQuantity <= 0) {
            throw new IllegalArgumentException("invalid reorder settings");
        }
        this.sku = sku;
        this.name = name;
        this.quantityOnHand = quantityOnHand;
        this.reorderThreshold = reorderThreshold;
        this.reorderQuantity = reorderQuantity;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public int getReorderQuantity() {
        return reorderQuantity;
    }

    void setQuantityOnHand(int quantityOnHand) {
        if (quantityOnHand < 0) {
            throw new IllegalArgumentException("quantityOnHand must be non-negative");
        }
        this.quantityOnHand = quantityOnHand;
    }
}
