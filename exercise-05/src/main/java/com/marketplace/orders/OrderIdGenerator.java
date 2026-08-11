package com.marketplace.orders;

import java.util.concurrent.atomic.AtomicLong;

public class OrderIdGenerator {
    private final AtomicLong sequence = new AtomicLong(1000);

    public String nextId() {
        return "ORD-" + sequence.getAndIncrement();
    }
}
