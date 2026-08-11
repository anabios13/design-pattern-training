package com.billing.charges;

import java.util.concurrent.atomic.AtomicInteger;

public class NovaPaySdk {
    private final AtomicInteger sequence = new AtomicInteger(500);
    private boolean forceFailure;
    private String forcedReason = "insufficient_funds";

    public void setForceFailure(boolean forceFailure) {
        this.forceFailure = forceFailure;
    }

    public void setForcedReason(String forcedReason) {
        this.forcedReason = forcedReason;
    }

    public NovaPayResponse submitPayment(NovaPayRequest request) {
        if (request == null) {
            return new NovaPayResponse(NovaPayStatus.ERROR, null, "null_request");
        }
        if (request.getCardReference() == null || request.getCardReference().isBlank()) {
            return new NovaPayResponse(NovaPayStatus.ERROR, null, "missing_card");
        }
        if (request.getAmountMajor() == null || request.getAmountMajor().signum() <= 0) {
            return new NovaPayResponse(NovaPayStatus.ERROR, null, "bad_amount");
        }
        if (request.getCurrencyCode() == null || request.getCurrencyCode().isBlank()) {
            return new NovaPayResponse(NovaPayStatus.ERROR, null, "bad_currency");
        }
        if (forceFailure) {
            return new NovaPayResponse(NovaPayStatus.DECLINED, null, forcedReason);
        }
        String id = "NOVA-" + sequence.getAndIncrement();
        return new NovaPayResponse(NovaPayStatus.APPROVED, id, null);
    }
}
