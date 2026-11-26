package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentStatus;

public record ShipmentResponse(
        ShipmentId shipmentId,
        StoreId storeId,
        CustomerId customerId,
        String deliveryAddress,
        ShipmentStatus status
) {
    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.id(),
                shipment.storeId(),
                shipment.customerId(),
                shipment.deliveryAddress(),
                shipment.status()
        );
    }
}
