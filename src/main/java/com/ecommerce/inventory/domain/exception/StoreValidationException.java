package com.ecommerce.inventory.domain.exception;

public class StoreValidationException extends RuntimeException {

    public StoreValidationException(String message) {
        super(message);
    }
}
