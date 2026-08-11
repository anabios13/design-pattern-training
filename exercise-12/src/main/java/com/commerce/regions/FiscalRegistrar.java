package com.commerce.regions;

public interface FiscalRegistrar {
    String register(String documentId, MoneyAmount gross);

    String idPrefix();
}
