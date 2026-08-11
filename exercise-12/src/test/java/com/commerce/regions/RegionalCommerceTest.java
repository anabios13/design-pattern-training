package com.commerce.regions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionalCommerceTest {
    private CommerceApp app;

    @BeforeEach
    void setUp() {
        app = CommerceApp.create();
    }

    @Test
    void euCheckoutUsesVatAndEuFiscalPrefix() {
        Cart cart = cart(RegionCodes.EU, "EUR", "100.00");
        CommerceDocument doc = app.checkout().checkout(cart);

        assertEquals("VAT", doc.getTaxLabel());
        assertEquals(new BigDecimal("100.00"), doc.getNet().getValue());
        assertEquals(new BigDecimal("20.00"), doc.getTax().getValue());
        assertEquals(new BigDecimal("120.00"), doc.getGross().getValue());
        assertTrue(doc.getInvoiceText().contains("VAT"));
        assertTrue(doc.getInvoiceText().contains("MARK=VAT"));
        assertTrue(doc.getFiscalId().startsWith("EU-FISC-"));
        assertEquals("CHECKOUT", doc.getDocumentKind());
    }

    @Test
    void usCheckoutUsesSalesTaxAndBankersRounding() {
        // 10.00 * 0.0875 = 0.875 -> HALF_EVEN to 0.88
        Cart cart = cart(RegionCodes.US, "USD", "10.00");
        CommerceDocument doc = app.checkout().checkout(cart);

        assertEquals("SalesTax", doc.getTaxLabel());
        assertEquals(new BigDecimal("10.00"), doc.getNet().getValue());
        assertEquals(new BigDecimal("0.88"), doc.getTax().getValue());
        assertEquals(new BigDecimal("10.88"), doc.getGross().getValue());
        assertTrue(doc.getInvoiceText().contains("SalesTax"));
        assertTrue(doc.getInvoiceText().contains("MARK=SalesTax"));
        assertTrue(doc.getFiscalId().startsWith("US-FISC-"));
    }

    @Test
    void uaeCheckoutUsesFivePercentVat() {
        Cart cart = cart(RegionCodes.UAE, "AED", "200.00");
        CommerceDocument doc = app.checkout().checkout(cart);

        assertEquals("VAT5", doc.getTaxLabel());
        assertEquals(new BigDecimal("200.00"), doc.getNet().getValue());
        assertEquals(new BigDecimal("10.00"), doc.getTax().getValue());
        assertEquals(new BigDecimal("210.00"), doc.getGross().getValue());
        assertTrue(doc.getInvoiceText().contains("VAT5"));
        assertTrue(doc.getFiscalId().startsWith("UAE-FISC-"));
    }

    @Test
    void brCheckoutUsesIcmsAndRoundsDown() {
        // 33.33 * 0.17 = 5.6661 -> DOWN to 5.66
        Cart cart = cart(RegionCodes.BR, "BRL", "33.33");
        CommerceDocument doc = app.checkout().checkout(cart);

        assertEquals("ICMS", doc.getTaxLabel());
        assertEquals(new BigDecimal("33.33"), doc.getNet().getValue());
        assertEquals(new BigDecimal("5.66"), doc.getTax().getValue());
        assertEquals(new BigDecimal("38.99"), doc.getGross().getValue());
        assertTrue(doc.getInvoiceText().contains("ICMS"));
        assertTrue(doc.getInvoiceText().contains("MARK=ICMS"));
        assertTrue(doc.getFiscalId().startsWith("BR-FISC-"));
    }

    @Test
    void refundKeepsRegionalConsistencyForEu() {
        Cart cart = cart(RegionCodes.EU, "EUR", "50.00");
        CommerceDocument doc = app.refunds().refund(cart, MoneyAmount.of("50.00", "EUR"));

        assertEquals("VAT", doc.getTaxLabel());
        assertEquals(new BigDecimal("10.00"), doc.getTax().getValue());
        assertTrue(doc.getInvoiceText().contains("MARK=VAT"));
        assertTrue(doc.getFiscalId().startsWith("EU-FISC-"));
        assertEquals("REFUND", doc.getDocumentKind());
    }

    @Test
    void creditNoteKeepsRegionalConsistencyForUs() {
        Cart cart = cart(RegionCodes.US, "USD", "10.00");
        CommerceDocument doc = app.creditNotes().issueCreditNote(cart, MoneyAmount.of("10.00", "USD"));

        assertEquals("SalesTax", doc.getTaxLabel());
        assertEquals(new BigDecimal("0.88"), doc.getTax().getValue());
        assertTrue(doc.getInvoiceText().startsWith("CREDIT|"));
        assertTrue(doc.getInvoiceText().contains("MARK=SalesTax"));
        assertTrue(doc.getFiscalId().startsWith("US-FISC-"));
        assertEquals("CREDIT_NOTE", doc.getDocumentKind());
    }

    @Test
    void allRegionsProduceMatchingTaxLabelAndInvoiceMark() {
        assertRegionConsistency(RegionCodes.EU, "EUR", "VAT");
        assertRegionConsistency(RegionCodes.US, "USD", "SalesTax");
        assertRegionConsistency(RegionCodes.UAE, "AED", "VAT5");
        assertRegionConsistency(RegionCodes.BR, "BRL", "ICMS");
    }

    private void assertRegionConsistency(String region, String currency, String expectedMark) {
        Cart cart = cart(region, currency, "100.00");
        CommerceDocument checkout = app.checkout().checkout(cart);
        CommerceDocument refund = app.refunds().refund(cart, MoneyAmount.of("20.00", currency));
        CommerceDocument credit = app.creditNotes().issueCreditNote(cart, MoneyAmount.of("15.00", currency));

        assertEquals(expectedMark, checkout.getTaxLabel());
        assertEquals(expectedMark, refund.getTaxLabel());
        assertEquals(expectedMark, credit.getTaxLabel());
        assertTrue(checkout.getInvoiceText().contains("MARK=" + expectedMark));
        assertTrue(refund.getInvoiceText().contains("MARK=" + expectedMark));
        assertTrue(credit.getInvoiceText().contains("MARK=" + expectedMark));
        assertTrue(checkout.getFiscalId().startsWith(region + "-FISC-")
                || checkout.getFiscalId().startsWith(regionPrefix(region)));
    }

    private String regionPrefix(String region) {
        return switch (region) {
            case RegionCodes.EU -> "EU-FISC-";
            case RegionCodes.US -> "US-FISC-";
            case RegionCodes.UAE -> "UAE-FISC-";
            case RegionCodes.BR -> "BR-FISC-";
            default -> region;
        };
    }

    private Cart cart(String region, String currency, String unitPrice) {
        Cart cart = new Cart("CART-" + region, region, currency);
        cart.addLine("SKU-1", "Item", MoneyAmount.of(unitPrice, currency), 1);
        return cart;
    }
}
