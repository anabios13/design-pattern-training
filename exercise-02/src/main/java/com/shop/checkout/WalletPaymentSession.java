package com.shop.checkout;

import java.math.BigDecimal;
import java.util.UUID;

public class WalletPaymentSession implements PaymentSession {

    private final String sessionId;
    private final BigDecimal amount;
    private final String currency;
    private final String walletAccountRef;

    public WalletPaymentSession(BigDecimal amount, String currency) {
        this.sessionId = "wallet-" + UUID.randomUUID();
        this.amount = amount;
        this.currency = currency;
        this.walletAccountRef = "wallet-pending";
    }

    @Override
    public String getProviderCode() {
        return PaymentProviderCodes.WALLET;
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

    public String getWalletAccountRef() {
        return walletAccountRef;
    }
}
