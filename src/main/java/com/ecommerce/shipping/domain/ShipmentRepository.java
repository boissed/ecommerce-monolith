package com.ecommerce.shipping.domain;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository {
    Shipment save(Shipment shipment);
    Optional<Shipment> findById(ShipmentId id);
    List<Shipment> findByStoreId(StoreId storeId);
    List<Shipment> findByCustomerId(CustomerId customerId);
    List<Shipment> findByStatus(ShipmentStatus status);
}
