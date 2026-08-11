package com.warehouse.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SalesChannelSync {
    private final List<ChannelUpdate> updates = new ArrayList<>();

    public void pushAvailability(String sku, int quantityOnHand) {
        updates.add(new ChannelUpdate(sku, quantityOnHand));
    }

    public List<ChannelUpdate> getUpdates() {
        return Collections.unmodifiableList(updates);
    }

    public void clear() {
        updates.clear();
    }

    public record ChannelUpdate(String sku, int quantityOnHand) {
    }
}
