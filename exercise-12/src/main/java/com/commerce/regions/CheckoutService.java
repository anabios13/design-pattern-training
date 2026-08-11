package com.commerce.regions;

public final class CheckoutService {
    private final DocumentIdGenerator documentIdGenerator;

    public CheckoutService(DocumentIdGenerator documentIdGenerator) {
        this.documentIdGenerator = documentIdGenerator;
    }

    public CommerceDocument checkout(Cart cart) {
        String region = cart.getRegionCode();
        TaxCalculator taxCalculator;
        InvoicePrinter invoicePrinter;
        FiscalRegistrar fiscalRegistrar;
        RoundingPolicy roundingPolicy;

        if (RegionCodes.EU.equals(region)) {
            taxCalculator = new EuTaxCalculator();
            invoicePrinter = new EuInvoicePrinter();
            fiscalRegistrar = new EuFiscalRegistrar();
            roundingPolicy = new EuRoundingPolicy();
        } else if (RegionCodes.US.equals(region)) {
            taxCalculator = new UsTaxCalculator();
            invoicePrinter = new UsInvoicePrinter();
            fiscalRegistrar = new UsFiscalRegistrar();
            roundingPolicy = new UsRoundingPolicy();
        } else if (RegionCodes.UAE.equals(region)) {
            taxCalculator = new UaeTaxCalculator();
            invoicePrinter = new UaeInvoicePrinter();
            fiscalRegistrar = new UaeFiscalRegistrar();
            roundingPolicy = new UaeRoundingPolicy();
        } else if (RegionCodes.BR.equals(region)) {
            taxCalculator = new BrTaxCalculator();
            invoicePrinter = new BrInvoicePrinter();
            fiscalRegistrar = new BrFiscalRegistrar();
            roundingPolicy = new BrRoundingPolicy();
        } else {
            throw new IllegalArgumentException("Unsupported region: " + region);
        }

        MoneyAmount net = roundingPolicy.round(cart.merchandiseTotal());
        MoneyAmount tax = roundingPolicy.round(taxCalculator.taxOn(net));
        MoneyAmount gross = roundingPolicy.round(net.plus(tax));
        String documentId = documentIdGenerator.next("CHK");
        String invoice = invoicePrinter.print(documentId, net, tax, gross, taxCalculator.taxLabel());
        String fiscalId = fiscalRegistrar.register(documentId, gross);

        return new CommerceDocument(
                documentId,
                region,
                net,
                tax,
                gross,
                taxCalculator.taxLabel(),
                invoice,
                fiscalId,
                "CHECKOUT"
        );
    }
}
