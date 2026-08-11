package com.shop.checkout;

import java.math.BigDecimal;

public class CheckoutService {

    public PaymentSession startPayment(String providerCode, BigDecimal amount, String currency) {
        requirePositiveAmount(amount);
        requireCurrency(currency);

        if (PaymentProviderCodes.CARD.equalsIgnoreCase(providerCode)) {
            return new CardPaymentSession(amount, currency.toUpperCase());
        } else if (PaymentProviderCodes.WALLET.equalsIgnoreCase(providerCode)) {
            return new WalletPaymentSession(amount, currency.toUpperCase());
        } else if (PaymentProviderCodes.BANK_TRANSFER.equalsIgnoreCase(providerCode)) {
            return new BankTransferSession(amount, currency.toUpperCase());
        }
        throw new UnknownPaymentProviderException("Unknown payment provider: " + providerCode);
    }

    private void requirePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void requireCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }
    }
}
