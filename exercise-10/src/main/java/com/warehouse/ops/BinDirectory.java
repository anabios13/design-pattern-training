package com.warehouse.ops;

import java.util.HashSet;
import java.util.Set;

public final class BinDirectory {
    private final Set<String> registered = new HashSet<>();

    public void register(BinLocation location) {
        registered.add(location.code());
    }

    public boolean contains(BinLocation location) {
        return registered.contains(location.code());
    }

    public void requireKnown(BinLocation location) {
        if (!contains(location)) {
            throw new UnknownBinException("Unknown bin " + location.code());
        }
    }
}
