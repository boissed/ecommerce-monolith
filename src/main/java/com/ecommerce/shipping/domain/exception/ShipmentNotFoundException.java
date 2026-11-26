package com.ecommerce.shipping.domain.exception;

import com.ecommerce.shipping.domain.ShipmentId;

public class ShipmentNotFoundException extends RuntimeException {

    public ShipmentNotFoundException(ShipmentId shipmentId) {
        super(String.format("Shipment not found with id: %d", shipmentId.value()));
    }

    public ShipmentNotFoundException(String message) {
        super(message);
    }
}
