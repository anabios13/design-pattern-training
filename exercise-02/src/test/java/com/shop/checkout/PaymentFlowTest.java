package com.shop.checkout;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentFlowTest {

    private CheckoutService checkoutService;
    private RefundService refundService;
    private AdminRechargeService adminRechargeService;

    @BeforeEach
    void setUp() {
        checkoutService = new CheckoutService();
        refundService = new RefundService();
        adminRechargeService = new AdminRechargeService();
    }

    @Test
    void startsCardPayment() {
        PaymentSession session = checkoutService.startPayment(
                PaymentProviderCodes.CARD, new BigDecimal("150.00"), "usd");

        assertEquals(PaymentProviderCodes.CARD, session.getProviderCode());
        assertEquals(new BigDecimal("150.00"), session.getAmount());
        assertEquals("USD", session.getCurrency());
        assertNotNull(session.getSessionId());
        assertTrue(session.getSessionId().startsWith("card-"));
    }

    @Test
    void startsWalletPayment() {
        PaymentSession session = checkoutService.startPayment(
                PaymentProviderCodes.WALLET, new BigDecimal("40.50"), "EUR");

        assertEquals(PaymentProviderCodes.WALLET, session.getProviderCode());
        assertEquals(new BigDecimal("40.50"), session.getAmount());
        assertEquals("EUR", session.getCurrency());
        assertTrue(session.getSessionId().startsWith("wallet-"));
    }

    @Test
    void startsBankTransferPayment() {
        PaymentSession session = checkoutService.startPayment(
                PaymentProviderCodes.BANK_TRANSFER, new BigDecimal("999.99"), "PLN");

        assertEquals(PaymentProviderCodes.BANK_TRANSFER, session.getProviderCode());
        assertEquals(new BigDecimal("999.99"), session.getAmount());
        assertEquals("PLN", session.getCurrency());
        assertTrue(session.getSessionId().startsWith("bank-"));
    }

    @Test
    void preparesCardRefund() {
        PaymentSession session = refundService.prepareRefund(
                PaymentProviderCodes.CARD, new BigDecimal("20.00"), "USD");

        assertEquals(PaymentProviderCodes.CARD, session.getProviderCode());
        assertEquals(new BigDecimal("20.00"), session.getAmount());
    }

    @Test
    void preparesWalletRefund() {
        PaymentSession session = refundService.prepareRefund(
                PaymentProviderCodes.WALLET, new BigDecimal("5.00"), "EUR");

        assertEquals(PaymentProviderCodes.WALLET, session.getProviderCode());
        assertEquals(new BigDecimal("5.00"), session.getAmount());
    }

    @Test
    void preparesBankTransferRefund() {
        PaymentSession session = refundService.prepareRefund(
                PaymentProviderCodes.BANK_TRANSFER, new BigDecimal("300.00"), "PLN");

        assertEquals(PaymentProviderCodes.BANK_TRANSFER, session.getProviderCode());
        assertEquals(new BigDecimal("300.00"), session.getAmount());
    }

    @Test
    void rechargesViaWallet() {
        PaymentSession session = adminRechargeService.recharge(
                PaymentProviderCodes.WALLET, new BigDecimal("75.00"), "USD");

        assertEquals(PaymentProviderCodes.WALLET, session.getProviderCode());
        assertEquals(new BigDecimal("75.00"), session.getAmount());
        assertEquals("USD", session.getCurrency());
    }

    @Test
    void checkoutRejectsUnknownProvider() {
        assertThrows(UnknownPaymentProviderException.class,
                () -> checkoutService.startPayment("CRYPTO", new BigDecimal("10"), "USD"));
    }

    @Test
    void refundRejectsUnknownProvider() {
        assertThrows(UnknownPaymentProviderException.class,
                () -> refundService.prepareRefund("CRYPTO", new BigDecimal("10"), "USD"));
    }

    @Test
    void rechargeRejectsUnknownProvider() {
        assertThrows(UnknownPaymentProviderException.class,
                () -> adminRechargeService.recharge("CRYPTO", new BigDecimal("10"), "USD"));
    }

    @Test
    void checkoutRejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> checkoutService.startPayment(PaymentProviderCodes.CARD, BigDecimal.ZERO, "USD"));
    }
}
