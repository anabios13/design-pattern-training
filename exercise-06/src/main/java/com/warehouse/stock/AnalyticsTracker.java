package com.warehouse.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnalyticsTracker {
    private final List<StockChangeEvent> events = new ArrayList<>();

    public void trackStockChange(String sku, int delta, int resultingQuantity, StockMutationSource source) {
        events.add(new StockChangeEvent(sku, delta, resultingQuantity, source));
    }

    public List<StockChangeEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public void clear() {
        events.clear();
    }

    public record StockChangeEvent(String sku, int delta, int resultingQuantity, StockMutationSource source) {
    }
}
