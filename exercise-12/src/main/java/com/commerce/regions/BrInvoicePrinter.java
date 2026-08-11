package com.commerce.regions;

public final class BrInvoicePrinter implements InvoicePrinter {
    @Override
    public String print(String documentId, MoneyAmount net, MoneyAmount tax, MoneyAmount gross, String taxLabel) {
        return "BR-INVOICE|" + documentId + "|NET=" + net.getValue() + "|ICMS=" + tax.getValue()
                + "|GROSS=" + gross.getValue() + "|MARK=ICMS";
    }
}
