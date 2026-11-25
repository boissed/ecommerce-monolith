package com.ecommerce.shipping.domain;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.exception.IllegalShipmentStateException;
import com.ecommerce.shipping.domain.exception.ShipmentValidationException;

import java.util.Objects;

public class Shipment {

    private static final int MAX_DELIVERY_ADDRESS_LENGTH = 512;

    private ShipmentId id;
    private StoreId storeId;
    private CustomerId customerId;
    private String deliveryAddress;
    private ShipmentStatus status;

    private Shipment() {
    }

    public static Shipment create(StoreId storeId, CustomerId customerId, String deliveryAddress) {
        return create(null, storeId, customerId, deliveryAddress);
    }

    public static Shipment create(ShipmentId id, StoreId storeId, CustomerId customerId, String deliveryAddress) {
        validateStoreId(storeId);
        validateCustomerId(customerId);
        validateDeliveryAddress(deliveryAddress);

        Shipment shipment = new Shipment();
        shipment.id = id;
        shipment.storeId = storeId;
        shipment.customerId = customerId;
        shipment.deliveryAddress = deliveryAddress;
        shipment.status = ShipmentStatus.CREATED;
        return shipment;
    }

    public static Shipment reconstitute(
            ShipmentId id,
            StoreId storeId,
            CustomerId customerId,
            String deliveryAddress,
            ShipmentStatus status
    ) {
        if (id == null) {
            throw new ShipmentValidationException("Shipment ID cannot be null when reconstituting");
        }
        if (status == null) {
            throw new ShipmentValidationException("Shipment status cannot be null when reconstituting");
        }
        validateStoreId(storeId);
        validateCustomerId(customerId);
        validateDeliveryAddress(deliveryAddress);

        Shipment shipment = new Shipment();
        shipment.id = id;
        shipment.storeId = storeId;
        shipment.customerId = customerId;
        shipment.deliveryAddress = deliveryAddress;
        shipment.status = status;
        return shipment;
    }

    public void markAsShipped() {
        if (this.status != ShipmentStatus.CREATED) {
            throw new IllegalShipmentStateException("Cannot ship shipment in status: " + this.status);
        }
        this.status = ShipmentStatus.SHIPPED;
    }

    public void markAsInTransit() {
        if (this.status != ShipmentStatus.SHIPPED) {
            throw new IllegalShipmentStateException("Cannot set in-transit for shipment in status: " + this.status);
        }
        this.status = ShipmentStatus.IN_TRANSIT;
    }

    public void markAsDelivered() {
        if (this.status != ShipmentStatus.IN_TRANSIT) {
            throw new IllegalShipmentStateException("Cannot deliver shipment in status: " + this.status);
        }
        this.status = ShipmentStatus.DELIVERED;
    }

    private static void validateStoreId(StoreId storeId) {
        if (storeId == null) {
            throw new ShipmentValidationException("Store ID cannot be null");
        }
    }

    private static void validateCustomerId(CustomerId customerId) {
        if (customerId == null) {
            throw new ShipmentValidationException("Customer ID cannot be null");
        }
    }

    private static void validateDeliveryAddress(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new ShipmentValidationException("Delivery address cannot be blank");
        }
        if (deliveryAddress.length() > MAX_DELIVERY_ADDRESS_LENGTH) {
            throw new ShipmentValidationException("Delivery address cannot exceed 512 characters");
        }
    }

    public ShipmentId id() {
        return id;
    }

    public StoreId storeId() {
        return storeId;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public String deliveryAddress() {
        return deliveryAddress;
    }

    public ShipmentStatus status() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Shipment shipment = (Shipment) o;
        return Objects.equals(id, shipment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}