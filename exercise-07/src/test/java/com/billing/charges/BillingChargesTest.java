package com.billing.charges;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillingChargesTest {

    private AcmePaySdk acmePaySdk;
    private OneTimeChargeService oneTimeChargeService;
    private SubscriptionBillingService subscriptionBillingService;

    @BeforeEach
    void setUp() {
        acmePaySdk = new AcmePaySdk();
        oneTimeChargeService = BillingApp.oneTimeWithAcme(acmePaySdk);
        subscriptionBillingService = BillingApp.subscriptionsWithAcme(acmePaySdk);
    }

    @Test
    void successfulOneTimeCharge() {
        ChargeRequest request = new ChargeRequest(
                "tok_visa_1",
                new BigDecimal("19.99"),
                "USD",
                "invoice-100"
        );

        ChargeResult result = oneTimeChargeService.charge(request);

        assertTrue(result.isSuccessful());
        assertTrue(result.getTransactionId().startsWith("ACME-"));
    }

    @Test
    void failedOneTimeCharge() {
        acmePaySdk.setForceFailure(true);
        acmePaySdk.setForcedErrorCode("INSUFFICIENT_FUNDS");

        ChargeResult result = oneTimeChargeService.charge(new ChargeRequest(
                "tok_visa_1",
                new BigDecimal("50.00"),
                "USD",
                "invoice-101"
        ));

        assertFalse(result.isSuccessful());
        assertEquals("INSUFFICIENT_FUNDS", result.getErrorCode());
    }

    @Test
    void subscriptionRenewalCharge() {
        ChargeResult result = subscriptionBillingService.renew(
                "sub-42",
                "tok_mc_9",
                new BigDecimal("9.50"),
                "EUR"
        );

        assertTrue(result.isSuccessful());
        assertTrue(result.getTransactionId().startsWith("ACME-"));
        assertTrue(result.getTransactionId().endsWith("#sub:sub-42"));
    }

    @Test
    void amountConvertedToCentsForAcme() {
        assertEquals(1999, OneTimeChargeService.toCents(new BigDecimal("19.99")));
        assertEquals(1000, OneTimeChargeService.toCents(new BigDecimal("10.00")));
        assertEquals(1, OneTimeChargeService.toCents(new BigDecimal("0.01")));
        assertEquals(1050, OneTimeChargeService.toCents(new BigDecimal("10.499")));
    }

    @Test
    void subscriptionFailurePropagatesErrorCode() {
        acmePaySdk.setForceFailure(true);
        acmePaySdk.setForcedErrorCode("CARD_EXPIRED");

        ChargeResult result = subscriptionBillingService.renew(
                "sub-7",
                "tok_old",
                new BigDecimal("15.00"),
                "USD"
        );

        assertFalse(result.isSuccessful());
        assertEquals("CARD_EXPIRED", result.getErrorCode());
    }

    @Test
    void novaSdkApprovesMajorUnitsWithoutCents() {
        NovaPaySdk nova = new NovaPaySdk();
        NovaPayResponse response = nova.submitPayment(new NovaPayRequest(
                "card-ref-1",
                new BigDecimal("19.99"),
                "USD",
                "invoice-200"
        ));

        assertEquals(NovaPayStatus.APPROVED, response.getStatus());
        assertTrue(response.getPaymentId().startsWith("NOVA-"));
    }
}
