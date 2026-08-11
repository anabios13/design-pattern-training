package com.billing.charges;

import java.math.BigDecimal;
import java.util.Objects;

public class ChargeRequest {
    private final String panToken;
    private final BigDecimal amount;
    private final String currency;
    private final String merchantReference;

    public ChargeRequest(String panToken, BigDecimal amount, String currency, String merchantReference) {
        if (panToken == null || panToken.isBlank()) {
            throw new IllegalArgumentException("panToken is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency is required");
        }
        this.panToken = panToken;
        this.amount = amount;
        this.currency = currency;
        this.merchantReference = merchantReference;
    }

    public String getPanToken() {
        return panToken;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getMerchantReference() {
        return merchantReference;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChargeRequest that)) {
            return false;
        }
        return Objects.equals(panToken, that.panToken)
                && Objects.equals(amount, that.amount)
                && Objects.equals(currency, that.currency)
                && Objects.equals(merchantReference, that.merchantReference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(panToken, amount, currency, merchantReference);
    }
}
