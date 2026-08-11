package com.shop.delivery;

public class InvalidDeliveryRequestException extends RuntimeException {

    public InvalidDeliveryRequestException(String message) {
        super(message);
    }
}
