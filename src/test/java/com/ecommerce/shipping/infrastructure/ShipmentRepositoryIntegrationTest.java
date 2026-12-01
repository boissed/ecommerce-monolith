package com.ecommerce.shipping.infrastructure;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentRepository;
import com.ecommerce.shipping.domain.ShipmentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ShipmentRepositoryImpl.class)
class ShipmentRepositoryIntegrationTest {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Test
    @DisplayName("should save and reconstitute a new shipment aggregate")
    void should_save_and_reconstitute_shipment() {
        // Arrange
        Shipment shipment = Shipment.create(
                new StoreId(10L),
                new CustomerId(200L),
                "123 Shipping Lane, Suite 100, New York, NY"
        );

        // Act
        Shipment savedShipment = shipmentRepository.save(shipment);

        // Assert
        assertThat(savedShipment.id()).isNotNull();
        assertThat(savedShipment.storeId()).isEqualTo(new StoreId(10L));
        assertThat(savedShipment.customerId()).isEqualTo(new CustomerId(200L));
        assertThat(savedShipment.deliveryAddress()).isEqualTo("123 Shipping Lane, Suite 100, New York, NY");
        assertThat(savedShipment.status()).isEqualTo(ShipmentStatus.CREATED);

        Optional<Shipment> foundShipmentOpt = shipmentRepository.findById(savedShipment.id());
        assertThat(foundShipmentOpt).isPresent();
        Shipment foundShipment = foundShipmentOpt.get();
        assertThat(foundShipment.id()).isEqualTo(savedShipment.id());
        assertThat(foundShipment.storeId()).isEqualTo(new StoreId(10L));
        assertThat(foundShipment.customerId()).isEqualTo(new CustomerId(200L));
        assertThat(foundShipment.deliveryAddress()).isEqualTo("123 Shipping Lane, Suite 100, New York, NY");
        assertThat(foundShipment.status()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    @DisplayName("should update an existing shipment aggregate")
    void should_update_existing_shipment() {
        // Arrange
        Shipment shipment = Shipment.create(
                new StoreId(10L),
                new CustomerId(200L),
                "123 Shipping Lane, Suite 100, New York, NY"
        );
        Shipment savedShipment = shipmentRepository.save(shipment);

        savedShipment.markAsShipped();
        savedShipment.markAsInTransit();

        // Act
        Shipment updatedShipment = shipmentRepository.save(savedShipment);

        // Assert
        assertThat(updatedShipment.id()).isEqualTo(savedShipment.id());
        assertThat(updatedShipment.status()).isEqualTo(ShipmentStatus.IN_TRANSIT);

        Optional<Shipment> foundShipmentOpt = shipmentRepository.findById(savedShipment.id());
        assertThat(foundShipmentOpt).isPresent();
        Shipment foundShipment = foundShipmentOpt.get();
        assertThat(foundShipment.id()).isEqualTo(savedShipment.id());
        assertThat(foundShipment.status()).isEqualTo(ShipmentStatus.IN_TRANSIT);
    }

    @Test
    @DisplayName("should return empty optional when shipment is not found by id")
    void should_return_empty_when_shipment_not_found_by_id() {
        // Act
        Optional<Shipment> notFoundById = shipmentRepository.findById(new ShipmentId(999999L));
        Optional<Shipment> notFoundByNull = shipmentRepository.findById(null);

        // Assert
        assertThat(notFoundById).isEmpty();
        assertThat(notFoundByNull).isEmpty();
    }
}