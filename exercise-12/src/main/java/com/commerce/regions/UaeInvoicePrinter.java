package com.commerce.regions;

public final class UaeInvoicePrinter implements InvoicePrinter {
    @Override
    public String print(String documentId, MoneyAmount net, MoneyAmount tax, MoneyAmount gross, String taxLabel) {
        return "UAE-INVOICE|" + documentId + "|NET=" + net.getValue() + "|VAT5=" + tax.getValue()
                + "|GROSS=" + gross.getValue() + "|MARK=VAT5";
    }
}
