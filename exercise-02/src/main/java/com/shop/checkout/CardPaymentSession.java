package com.shop.checkout;

import java.math.BigDecimal;
import java.util.UUID;

public class CardPaymentSession implements PaymentSession {

    private final String sessionId;
    private final BigDecimal amount;
    private final String currency;
    private final String maskedPanHint;

    public CardPaymentSession(BigDecimal amount, String currency) {
        this.sessionId = "card-" + UUID.randomUUID();
        this.amount = amount;
        this.currency = currency;
        this.maskedPanHint = "****";
    }

    @Override
    public String getProviderCode() {
        return PaymentProviderCodes.CARD;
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

    public String getMaskedPanHint() {
        return maskedPanHint;
    }
}
