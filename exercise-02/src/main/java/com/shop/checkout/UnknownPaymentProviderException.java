package com.shop.checkout;

public class UnknownPaymentProviderException extends RuntimeException {

    public UnknownPaymentProviderException(String message) {
        super(message);
    }
}
