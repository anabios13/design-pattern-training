package com.commerce.regions;

public final class EuInvoicePrinter implements InvoicePrinter {
    @Override
    public String print(String documentId, MoneyAmount net, MoneyAmount tax, MoneyAmount gross, String taxLabel) {
        return "EU-INVOICE|" + documentId + "|NET=" + net.getValue() + "|VAT=" + tax.getValue()
                + "|GROSS=" + gross.getValue() + "|MARK=VAT";
    }
}
