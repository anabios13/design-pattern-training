package com.commerce.regions;

public final class CommerceDocument {
    private final String documentId;
    private final String regionCode;
    private final MoneyAmount net;
    private final MoneyAmount tax;
    private final MoneyAmount gross;
    private final String taxLabel;
    private final String invoiceText;
    private final String fiscalId;
    private final String documentKind;

    public CommerceDocument(
            String documentId,
            String regionCode,
            MoneyAmount net,
            MoneyAmount tax,
            MoneyAmount gross,
            String taxLabel,
            String invoiceText,
            String fiscalId,
            String documentKind
    ) {
        this.documentId = documentId;
        this.regionCode = regionCode;
        this.net = net;
        this.tax = tax;
        this.gross = gross;
        this.taxLabel = taxLabel;
        this.invoiceText = invoiceText;
        this.fiscalId = fiscalId;
        this.documentKind = documentKind;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public MoneyAmount getNet() {
        return net;
    }

    public MoneyAmount getTax() {
        return tax;
    }

    public MoneyAmount getGross() {
        return gross;
    }

    public String getTaxLabel() {
        return taxLabel;
    }

    public String getInvoiceText() {
        return invoiceText;
    }

    public String getFiscalId() {
        return fiscalId;
    }

    public String getDocumentKind() {
        return documentKind;
    }
}
