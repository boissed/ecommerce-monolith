package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.ShipmentStatus;

import java.util.List;

public interface ShipmentApplicationService {
    ShipmentResponse createShipment(CreateShipmentCommand command);
    ShipmentResponse shipPackage(ShipPackageCommand command);
    ShipmentResponse trackShipmentInTransit(TrackShipmentInTransitCommand command);
    ShipmentResponse deliverShipment(DeliverShipmentCommand command);
    ShipmentResponse getShipmentById(GetShipmentQuery query);
    List<ShipmentResponse> getShipmentsByStore(StoreId storeId);
    List<ShipmentResponse> getShipmentsByCustomer(CustomerId customerId);
    List<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status);
}