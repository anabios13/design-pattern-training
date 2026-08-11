package com.warehouse.stock;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class StockCatalog {
    private final Map<String, StockItem> items = new HashMap<>();

    public void put(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is required");
        }
        items.put(item.getSku(), item);
    }

    public Optional<StockItem> find(String sku) {
        return Optional.ofNullable(items.get(sku));
    }

    public StockItem require(String sku) {
        return find(sku).orElseThrow(() -> new IllegalArgumentException("unknown sku: " + sku));
    }

    public Collection<StockItem> all() {
        return items.values();
    }

    public void clear() {
        items.clear();
    }
}
