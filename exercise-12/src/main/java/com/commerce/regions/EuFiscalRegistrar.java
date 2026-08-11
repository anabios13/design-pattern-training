package com.commerce.regions;

import java.util.concurrent.atomic.AtomicInteger;

public final class EuFiscalRegistrar implements FiscalRegistrar {
    private final AtomicInteger sequence = new AtomicInteger(1);

    @Override
    public String register(String documentId, MoneyAmount gross) {
        return idPrefix() + "-" + sequence.getAndIncrement() + "-" + documentId;
    }

    @Override
    public String idPrefix() {
        return "EU-FISC";
    }
}
