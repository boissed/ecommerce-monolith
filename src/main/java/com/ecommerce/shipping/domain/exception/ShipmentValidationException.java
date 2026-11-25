package com.ecommerce.shipping.domain.exception;

public class ShipmentValidationException extends RuntimeException {

    public ShipmentValidationException(String message) {
        super(message);
    }
}
