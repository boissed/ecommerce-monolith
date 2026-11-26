package com.ecommerce.shipping.application;

public interface ShipmentApplicationService {
    ShipmentResponse createShipment(CreateShipmentCommand command);
}
