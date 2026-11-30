package com.ecommerce.shipping.application;

public interface ShipmentApplicationService {
    ShipmentResponse createShipment(CreateShipmentCommand command);
    ShipmentResponse shipPackage(ShipPackageCommand command);
    ShipmentResponse trackShipmentInTransit(TrackShipmentInTransitCommand command);
    ShipmentResponse deliverShipment(DeliverShipmentCommand command);
    ShipmentResponse getShipmentById(GetShipmentQuery query);
}