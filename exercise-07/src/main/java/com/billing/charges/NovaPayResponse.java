package com.billing.charges;

public class NovaPayResponse {
    private final NovaPayStatus status;
    private final String paymentId;
    private final String failureReason;

    public NovaPayResponse(NovaPayStatus status, String paymentId, String failureReason) {
        this.status = status;
        this.paymentId = paymentId;
        this.failureReason = failureReason;
    }

    public NovaPayStatus getStatus() {
        return status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
