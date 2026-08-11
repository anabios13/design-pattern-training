package com.billing.charges;

public class ChargeResult {
    private final boolean successful;
    private final String transactionId;
    private final String errorCode;

    private ChargeResult(boolean successful, String transactionId, String errorCode) {
        this.successful = successful;
        this.transactionId = transactionId;
        this.errorCode = errorCode;
    }

    public static ChargeResult success(String transactionId) {
        return new ChargeResult(true, transactionId, null);
    }

    public static ChargeResult failure(String errorCode) {
        return new ChargeResult(false, null, errorCode);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
