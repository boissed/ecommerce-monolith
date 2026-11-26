package com.ecommerce.shipping.application;

import com.ecommerce.shipping.domain.ShipmentId;

public record TrackShipmentInTransitCommand(
        ShipmentId shipmentId
) {
}