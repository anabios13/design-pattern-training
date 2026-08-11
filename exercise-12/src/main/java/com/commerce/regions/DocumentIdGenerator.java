package com.commerce.regions;

import java.util.concurrent.atomic.AtomicLong;

public final class DocumentIdGenerator {
    private final AtomicLong sequence = new AtomicLong(1);

    public String next(String prefix) {
        return prefix + "-" + sequence.getAndIncrement();
    }
}
