package com.ecommerce.shipping.domain.event;

import com.ecommerce.shipping.domain.ShipmentId;

import java.time.Instant;

public record ShipmentShippedEvent(
        ShipmentId shipmentId,
        Instant occurredAt
) {
}
