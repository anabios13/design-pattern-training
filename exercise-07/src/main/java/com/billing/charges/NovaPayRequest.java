package com.billing.charges;

import java.math.BigDecimal;

public class NovaPayRequest {
    private final String cardReference;
    private final BigDecimal amountMajor;
    private final String currencyCode;
    private final String merchantReference;

    public NovaPayRequest(String cardReference, BigDecimal amountMajor, String currencyCode, String merchantReference) {
        this.cardReference = cardReference;
        this.amountMajor = amountMajor;
        this.currencyCode = currencyCode;
        this.merchantReference = merchantReference;
    }

    public String getCardReference() {
        return cardReference;
    }

    public BigDecimal getAmountMajor() {
        return amountMajor;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getMerchantReference() {
        return merchantReference;
    }
}
