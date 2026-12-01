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

import java.util.List;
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
        // Given
        Shipment shipment = Shipment.create(
                new StoreId(1L),
                new CustomerId(1L),
                "123 Shipping Lane, Suite 100, New York, NY"
        );

        // When
        Shipment savedShipment = shipmentRepository.save(shipment);

        // Then
        assertThat(savedShipment.id()).isNotNull();
        assertThat(savedShipment.storeId()).isEqualTo(new StoreId(1L));
        assertThat(savedShipment.customerId()).isEqualTo(new CustomerId(1L));
        assertThat(savedShipment.deliveryAddress()).isEqualTo("123 Shipping Lane, Suite 100, New York, NY");
        assertThat(savedShipment.status()).isEqualTo(ShipmentStatus.CREATED);

        Optional<Shipment> foundShipmentOpt = shipmentRepository.findById(savedShipment.id());
        assertThat(foundShipmentOpt).isPresent();
        Shipment foundShipment = foundShipmentOpt.get();
        assertThat(foundShipment.id()).isEqualTo(savedShipment.id());
        assertThat(foundShipment.storeId()).isEqualTo(new StoreId(1L));
        assertThat(foundShipment.customerId()).isEqualTo(new CustomerId(1L));
        assertThat(foundShipment.deliveryAddress()).isEqualTo("123 Shipping Lane, Suite 100, New York, NY");
        assertThat(foundShipment.status()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    @DisplayName("should update an existing shipment aggregate")
    void should_update_existing_shipment() {
        // Given
        Shipment shipment = Shipment.create(
                new StoreId(1L),
                new CustomerId(1L),
                "123 Shipping Lane, Suite 100, New York, NY"
        );
        Shipment savedShipment = shipmentRepository.save(shipment);

        savedShipment.markAsShipped();
        savedShipment.markAsInTransit();

        // When
        Shipment updatedShipment = shipmentRepository.save(savedShipment);

        // Then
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
        // When
        Optional<Shipment> notFoundById = shipmentRepository.findById(new ShipmentId(999999L));
        Optional<Shipment> notFoundByNull = shipmentRepository.findById(null);

        // Then
        assertThat(notFoundById).isEmpty();
        assertThat(notFoundByNull).isEmpty();
    }

    @Test
    @DisplayName("should find shipments by store id")
    void should_find_shipments_by_store_id() {
        // Given
        StoreId storeId1 = new StoreId(1L);
        StoreId storeId2 = new StoreId(2L);

        Shipment shipment1 = shipmentRepository.save(
                Shipment.create(storeId1, new CustomerId(1L), "Address 1, City A")
        );
        Shipment shipment2 = shipmentRepository.save(
                Shipment.create(storeId1, new CustomerId(2L), "Address 2, City B")
        );
        Shipment shipmentOtherStore = shipmentRepository.save(
                Shipment.create(storeId2, new CustomerId(1L), "Address 3, City C")
        );

        // When
        List<Shipment> store1Shipments = shipmentRepository.findByStoreId(storeId1);

        // Then
        assertThat(store1Shipments)
                .extracting(Shipment::id)
                .contains(shipment1.id(), shipment2.id())
                .doesNotContain(shipmentOtherStore.id());
    }

    @Test
    @DisplayName("should return empty list when no shipments found for store id or when store id is null")
    void should_return_empty_list_when_no_shipments_found_for_store_id() {
        // When
        List<Shipment> emptyResults = shipmentRepository.findByStoreId(new StoreId(999999L));
        List<Shipment> nullResults = shipmentRepository.findByStoreId(null);

        // Then
        assertThat(emptyResults).isEmpty();
        assertThat(nullResults).isEmpty();
    }

    @Test
    @DisplayName("should find shipments by customer id")
    void should_find_shipments_by_customer_id() {
        // Given
        CustomerId customerId1 = new CustomerId(1L);
        CustomerId customerId2 = new CustomerId(2L);

        Shipment shipment1 = shipmentRepository.save(
                Shipment.create(new StoreId(1L), customerId1, "Address 1, City A")
        );
        Shipment shipment2 = shipmentRepository.save(
                Shipment.create(new StoreId(2L), customerId1, "Address 2, City B")
        );
        Shipment shipmentOtherCustomer = shipmentRepository.save(
                Shipment.create(new StoreId(1L), customerId2, "Address 3, City C")
        );

        // When
        List<Shipment> customer1Shipments = shipmentRepository.findByCustomerId(customerId1);

        // Then
        assertThat(customer1Shipments)
                .extracting(Shipment::id)
                .contains(shipment1.id(), shipment2.id())
                .doesNotContain(shipmentOtherCustomer.id());
    }

    @Test
    @DisplayName("should return empty list when no shipments found for customer id or when customer id is null")
    void should_return_empty_list_when_no_shipments_found_for_customer_id() {
        // When
        List<Shipment> emptyResults = shipmentRepository.findByCustomerId(new CustomerId(999999L));
        List<Shipment> nullResults = shipmentRepository.findByCustomerId(null);

        // Then
        assertThat(emptyResults).isEmpty();
        assertThat(nullResults).isEmpty();
    }

    @Test
    @DisplayName("should find shipments by status")
    void should_find_shipments_by_status() {
        // Given
        Shipment createdShipment = shipmentRepository.save(
                Shipment.create(new StoreId(1L), new CustomerId(1L), "Address 1, City A")
        );

        Shipment inTransitShipment = shipmentRepository.save(
                Shipment.create(new StoreId(1L), new CustomerId(2L), "Address 2, City B")
        );
        inTransitShipment.markAsShipped();
        inTransitShipment.markAsInTransit();
        shipmentRepository.save(inTransitShipment);

        // When
        List<Shipment> inTransitShipments = shipmentRepository.findByStatus(ShipmentStatus.IN_TRANSIT);

        // Then
        assertThat(inTransitShipments)
                .extracting(Shipment::id)
                .contains(inTransitShipment.id())
                .doesNotContain(createdShipment.id());
    }

    @Test
    @DisplayName("should return empty list when status is null")
    void should_return_empty_list_when_no_shipments_found_for_status() {
        // When
        List<Shipment> nullResults = shipmentRepository.findByStatus(null);

        // Then
        assertThat(nullResults).isEmpty();
    }
}