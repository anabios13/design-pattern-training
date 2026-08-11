package com.warehouse.ops;

import java.util.Objects;

public final class BinLocation {
    private final String zone;
    private final String aisle;
    private final String slot;

    public BinLocation(String zone, String aisle, String slot) {
        this.zone = Objects.requireNonNull(zone);
        this.aisle = Objects.requireNonNull(aisle);
        this.slot = Objects.requireNonNull(slot);
    }

    public String getZone() {
        return zone;
    }

    public String getAisle() {
        return aisle;
    }

    public String getSlot() {
        return slot;
    }

    public String code() {
        return zone + "-" + aisle + "-" + slot;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BinLocation that)) {
            return false;
        }
        return zone.equals(that.zone) && aisle.equals(that.aisle) && slot.equals(that.slot);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zone, aisle, slot);
    }

    @Override
    public String toString() {
        return code();
    }
}
