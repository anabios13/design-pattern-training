package com.commerce.regions;

public final class UsInvoicePrinter implements InvoicePrinter {
    @Override
    public String print(String documentId, MoneyAmount net, MoneyAmount tax, MoneyAmount gross, String taxLabel) {
        return "US-INVOICE|" + documentId + "|NET=" + net.getValue() + "|SalesTax=" + tax.getValue()
                + "|GROSS=" + gross.getValue() + "|MARK=SalesTax";
    }
}
