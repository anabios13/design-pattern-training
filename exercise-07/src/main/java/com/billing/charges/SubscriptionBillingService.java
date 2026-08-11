package com.billing.charges;

import java.math.BigDecimal;
import java.util.Objects;

public class SubscriptionBillingService {
    private final AcmePaySdk acmePaySdk;

    public SubscriptionBillingService(AcmePaySdk acmePaySdk) {
        this.acmePaySdk = Objects.requireNonNull(acmePaySdk);
    }

    public ChargeResult renew(String subscriptionId, String panToken, BigDecimal monthlyAmount, String currency) {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new IllegalArgumentException("subscriptionId is required");
        }
        if (panToken == null || panToken.isBlank()) {
            throw new IllegalArgumentException("panToken is required");
        }
        if (monthlyAmount == null || monthlyAmount.signum() <= 0) {
            throw new IllegalArgumentException("monthlyAmount must be positive");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency is required");
        }

        int amountCents = OneTimeChargeService.toCents(monthlyAmount);
        String raw = acmePaySdk.chargeCard(panToken, amountCents, currency);
        ChargeResult result = OneTimeChargeService.parseAcme(raw);
        if (result.isSuccessful()) {
            return ChargeResult.success(result.getTransactionId() + "#sub:" + subscriptionId);
        }
        return result;
    }
}
