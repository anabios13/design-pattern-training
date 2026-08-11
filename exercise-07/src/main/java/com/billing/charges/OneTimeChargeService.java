package com.billing.charges;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class OneTimeChargeService {
    private final AcmePaySdk acmePaySdk;

    public OneTimeChargeService(AcmePaySdk acmePaySdk) {
        this.acmePaySdk = Objects.requireNonNull(acmePaySdk);
    }

    public ChargeResult charge(ChargeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required");
        }
        int amountCents = toCents(request.getAmount());
        String raw = acmePaySdk.chargeCard(request.getPanToken(), amountCents, request.getCurrency());
        return parseAcme(raw);
    }

    static int toCents(BigDecimal amount) {
        return amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    static ChargeResult parseAcme(String raw) {
        if (raw == null || raw.isBlank()) {
            return ChargeResult.failure("EMPTY_RESPONSE");
        }
        if (raw.startsWith("OK:")) {
            return ChargeResult.success(raw.substring(3));
        }
        if (raw.startsWith("ERR:")) {
            return ChargeResult.failure(raw.substring(4));
        }
        return ChargeResult.failure("UNKNOWN_RESPONSE");
    }
}
