package com.ecommerce.shipping.domain;

public record ShipmentId(Long value) {

    public ShipmentId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Shipment ID must be positive");
        }
    }
}
