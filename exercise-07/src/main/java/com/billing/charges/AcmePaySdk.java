package com.billing.charges;

import java.util.concurrent.atomic.AtomicInteger;

public class AcmePaySdk {
    private final AtomicInteger sequence = new AtomicInteger(100);
    private boolean forceFailure;
    private String forcedErrorCode = "DECLINED";

    public void setForceFailure(boolean forceFailure) {
        this.forceFailure = forceFailure;
    }

    public void setForcedErrorCode(String forcedErrorCode) {
        this.forcedErrorCode = forcedErrorCode;
    }

    public String chargeCard(String panToken, int amountCents, String currency) {
        if (panToken == null || panToken.isBlank()) {
            return "ERR:MISSING_PAN";
        }
        if (amountCents <= 0) {
            return "ERR:BAD_AMOUNT";
        }
        if (currency == null || currency.isBlank()) {
            return "ERR:BAD_CURRENCY";
        }
        if (forceFailure) {
            return "ERR:" + forcedErrorCode;
        }
        return "OK:ACME-" + sequence.getAndIncrement();
    }
}
