package com.ecommerce.shipping.domain.exception;

public class IllegalShipmentStateException extends RuntimeException {

    public IllegalShipmentStateException(String message) {
        super(message);
    }
}
