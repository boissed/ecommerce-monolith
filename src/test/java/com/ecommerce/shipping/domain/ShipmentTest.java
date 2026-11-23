package com.ecommerce.shipping.domain;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
}
