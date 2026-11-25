package com.ecommerce.shipping.domain;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.exception.IllegalShipmentStateException;
import com.ecommerce.shipping.domain.exception.ShipmentValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentTest {

    @Test
    @DisplayName("should create shipment with valid attributes")
    void should_create_shipment_with_valid_attributes() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";

        Shipment shipment = Shipment.create(storeId, customerId, deliveryAddress);

        assertThat(shipment).isNotNull();
        assertThat(shipment.id()).isNull();
        assertThat(shipment.storeId()).isEqualTo(storeId);
        assertThat(shipment.customerId()).isEqualTo(customerId);
        assertThat(shipment.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(shipment.status()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    @DisplayName("should create shipment with pre-assigned id")
    void should_create_shipment_with_pre_assigned_id() {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";

        Shipment shipment = Shipment.create(shipmentId, storeId, customerId, deliveryAddress);

        assertThat(shipment).isNotNull();
        assertThat(shipment.id()).isEqualTo(shipmentId);
        assertThat(shipment.storeId()).isEqualTo(storeId);
        assertThat(shipment.customerId()).isEqualTo(customerId);
        assertThat(shipment.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(shipment.status()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    @DisplayName("should reconstitute shipment")
    void should_reconstitute_shipment() {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        ShipmentStatus status = ShipmentStatus.SHIPPED;

        Shipment shipment = Shipment.reconstitute(shipmentId, storeId, customerId, deliveryAddress, status);

        assertThat(shipment).isNotNull();
        assertThat(shipment.id()).isEqualTo(shipmentId);
        assertThat(shipment.storeId()).isEqualTo(storeId);
        assertThat(shipment.customerId()).isEqualTo(customerId);
        assertThat(shipment.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(shipment.status()).isEqualTo(ShipmentStatus.SHIPPED);
    }

    @Test
    @DisplayName("should throw exception when reconstituting shipment with null id")
    void should_throw_exception_when_reconstituting_shipment_with_null_id() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";

        assertThatThrownBy(() -> Shipment.reconstitute(null, storeId, customerId, deliveryAddress, ShipmentStatus.CREATED))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Shipment ID cannot be null when reconstituting");
    }

    @Test
    @DisplayName("should throw exception when reconstituting shipment with null status")
    void should_throw_exception_when_reconstituting_shipment_with_null_status() {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";

        assertThatThrownBy(() -> Shipment.reconstitute(shipmentId, storeId, customerId, deliveryAddress, null))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Shipment status cannot be null when reconstituting");
    }

    @Test
    @DisplayName("should throw exception when creating shipment with null store id")
    void should_throw_exception_when_creating_shipment_with_null_store_id() {
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";

        assertThatThrownBy(() -> Shipment.create(null, customerId, deliveryAddress))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Store ID cannot be null");
    }

    @Test
    @DisplayName("should throw exception when creating shipment with null customer id")
    void should_throw_exception_when_creating_shipment_with_null_customer_id() {
        StoreId storeId = new StoreId(1L);
        String deliveryAddress = "123 Main Street, Springfield";

        assertThatThrownBy(() -> Shipment.create(storeId, null, deliveryAddress))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Customer ID cannot be null");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    @DisplayName("should throw exception when delivery address is blank")
    void should_throw_exception_when_delivery_address_is_blank(String invalidAddress) {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);

        assertThatThrownBy(() -> Shipment.create(storeId, customerId, invalidAddress))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Delivery address cannot be blank");
    }

    @Test
    @DisplayName("should throw exception when delivery address exceeds max length")
    void should_throw_exception_when_delivery_address_exceeds_max_length() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String longAddress = "A".repeat(513);

        assertThatThrownBy(() -> Shipment.create(storeId, customerId, longAddress))
                .isInstanceOf(ShipmentValidationException.class)
                .hasMessage("Delivery address cannot exceed 512 characters");
    }

    @Test
    @DisplayName("should transition from created to shipped")
    void should_transition_from_created_to_shipped() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.create(storeId, customerId, deliveryAddress);

        shipment.markAsShipped();

        assertThat(shipment.status()).isEqualTo(ShipmentStatus.SHIPPED);
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = {"SHIPPED", "IN_TRANSIT", "DELIVERED"})
    @DisplayName("should throw exception when shipping from invalid state")
    void should_throw_exception_when_shipping_from_invalid_state(ShipmentStatus nonCreatedStatus) {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.reconstitute(shipmentId, storeId, customerId, deliveryAddress, nonCreatedStatus);

        assertThatThrownBy(shipment::markAsShipped)
                .isInstanceOf(IllegalShipmentStateException.class)
                .hasMessage("Cannot ship shipment in status: " + nonCreatedStatus);
    }

    @Test
    @DisplayName("should transition from shipped to in transit")
    void should_transition_from_shipped_to_in_transit() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.create(storeId, customerId, deliveryAddress);
        shipment.markAsShipped();

        shipment.markAsInTransit();

        assertThat(shipment.status()).isEqualTo(ShipmentStatus.IN_TRANSIT);
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = {"CREATED", "IN_TRANSIT", "DELIVERED"})
    @DisplayName("should throw exception when setting in transit from invalid state")
    void should_throw_exception_when_setting_in_transit_from_invalid_state(ShipmentStatus nonShippedStatus) {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.reconstitute(shipmentId, storeId, customerId, deliveryAddress, nonShippedStatus);

        assertThatThrownBy(shipment::markAsInTransit)
                .isInstanceOf(IllegalShipmentStateException.class)
                .hasMessage("Cannot set in-transit for shipment in status: " + nonShippedStatus);
    }

    @Test
    @DisplayName("should transition from in transit to delivered")
    void should_transition_from_in_transit_to_delivered() {
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.create(storeId, customerId, deliveryAddress);
        shipment.markAsShipped();
        shipment.markAsInTransit();

        shipment.markAsDelivered();

        assertThat(shipment.status()).isEqualTo(ShipmentStatus.DELIVERED);
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = {"CREATED", "SHIPPED", "DELIVERED"})
    @DisplayName("should throw exception when delivering from invalid state")
    void should_throw_exception_when_delivering_from_invalid_state(ShipmentStatus nonInTransitStatus) {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street, Springfield";
        Shipment shipment = Shipment.reconstitute(shipmentId, storeId, customerId, deliveryAddress, nonInTransitStatus);

        assertThatThrownBy(shipment::markAsDelivered)
                .isInstanceOf(IllegalShipmentStateException.class)
                .hasMessage("Cannot deliver shipment in status: " + nonInTransitStatus);
    }

    @Test
    @DisplayName("should verify shipment equality based on id")
    void should_verify_shipment_equality() {
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId1 = new StoreId(1L);
        StoreId storeId2 = new StoreId(2L);
        CustomerId customerId1 = new CustomerId(10L);
        CustomerId customerId2 = new CustomerId(20L);

        Shipment shipment1 = Shipment.reconstitute(shipmentId, storeId1, customerId1, "Address 1", ShipmentStatus.CREATED);
        Shipment shipment2 = Shipment.reconstitute(shipmentId, storeId2, customerId2, "Address 2", ShipmentStatus.DELIVERED);
        Shipment shipment3 = Shipment.reconstitute(new ShipmentId(200L), storeId1, customerId1, "Address 1", ShipmentStatus.CREATED);

        assertThat(shipment1)
                .isEqualTo(shipment2)
                .hasSameHashCodeAs(shipment2)
                .isNotEqualTo(shipment3)
                .isNotEqualTo(null)
                .isNotEqualTo(new Object());
    }
}