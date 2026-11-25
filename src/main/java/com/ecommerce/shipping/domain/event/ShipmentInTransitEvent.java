package com.ecommerce.shipping.domain.event;

import com.ecommerce.shipping.domain.ShipmentId;

import java.time.Instant;

public record ShipmentInTransitEvent(
        ShipmentId shipmentId,
        Instant occurredAt
) {
}
