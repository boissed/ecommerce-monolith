package com.ecommerce.shipping.domain.event;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.ShipmentId;

import java.time.Instant;

public record ShipmentCreatedEvent(
        ShipmentId shipmentId,
        StoreId storeId,
        CustomerId customerId,
        String deliveryAddress,
        Instant occurredAt
) {
}
