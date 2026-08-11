package com.commerce.regions;

public interface InvoicePrinter {
    String print(String documentId, MoneyAmount net, MoneyAmount tax, MoneyAmount gross, String taxLabel);
}
