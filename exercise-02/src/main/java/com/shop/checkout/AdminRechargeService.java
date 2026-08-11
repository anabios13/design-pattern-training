package com.shop.checkout;

import java.math.BigDecimal;

public class AdminRechargeService {

    public PaymentSession recharge(String providerCode, BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Recharge amount must be greater than zero");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }

        if (PaymentProviderCodes.CARD.equalsIgnoreCase(providerCode)) {
            return new CardPaymentSession(amount, currency.toUpperCase());
        } else if (PaymentProviderCodes.WALLET.equalsIgnoreCase(providerCode)) {
            return new WalletPaymentSession(amount, currency.toUpperCase());
        } else if (PaymentProviderCodes.BANK_TRANSFER.equalsIgnoreCase(providerCode)) {
            return new BankTransferSession(amount, currency.toUpperCase());
        }
        throw new UnknownPaymentProviderException("Unknown payment provider: " + providerCode);
    }
}
