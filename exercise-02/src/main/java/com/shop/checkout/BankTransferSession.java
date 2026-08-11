package com.shop.checkout;

import java.math.BigDecimal;
import java.util.UUID;

public class BankTransferSession implements PaymentSession {

    private final String sessionId;
    private final BigDecimal amount;
    private final String currency;
    private final String paymentReference;

    public BankTransferSession(BigDecimal amount, String currency) {
        this.sessionId = "bank-" + UUID.randomUUID();
        this.amount = amount;
        this.currency = currency;
        this.paymentReference = "BT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public String getProviderCode() {
        return PaymentProviderCodes.BANK_TRANSFER;
    }

    @Override
    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String getCurrency() {
        return currency;
    }

    @Override
    public String getSessionId() {
        return sessionId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }
}
