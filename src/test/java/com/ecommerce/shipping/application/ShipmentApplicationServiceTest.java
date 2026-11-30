package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentRepository;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.event.ShipmentCreatedEvent;
import com.ecommerce.shipping.domain.event.ShipmentDeliveredEvent;
import com.ecommerce.shipping.domain.event.ShipmentInTransitEvent;
import com.ecommerce.shipping.domain.event.ShipmentShippedEvent;
import com.ecommerce.shipping.domain.exception.ShipmentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Shipment Application Service - Unit Tests")
class ShipmentApplicationServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ShipmentApplicationService shipmentService;

    @BeforeEach
    void setUp() {
        shipmentService = new ShipmentApplicationServiceImpl(
                shipmentRepository,
                eventPublisher
        );
    }

    @Test
    @DisplayName("Should create shipment, persist it, publish ShipmentCreatedEvent and return ShipmentResponse")
    void should_create_shipment_and_publish_event() {
        // Given
        StoreId storeId = new StoreId(10L);
        CustomerId customerId = new CustomerId(20L);
        String deliveryAddress = "123 Main Street, Springfield";
        CreateShipmentCommand command = new CreateShipmentCommand(storeId, customerId, deliveryAddress);

        Shipment savedShipment = Shipment.create(
                new ShipmentId(1L),
                storeId,
                customerId,
                deliveryAddress
        );

        when(shipmentRepository.save(any(Shipment.class))).thenReturn(savedShipment);

        // When
        ShipmentResponse response = shipmentService.createShipment(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(response.storeId()).isEqualTo(storeId);
        assertThat(response.customerId()).isEqualTo(customerId);
        assertThat(response.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(response.status()).isEqualTo(ShipmentStatus.CREATED);

        ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);
        verify(shipmentRepository).save(shipmentCaptor.capture());
        Shipment capturedShipment = shipmentCaptor.getValue();
        assertThat(capturedShipment.storeId()).isEqualTo(storeId);
        assertThat(capturedShipment.customerId()).isEqualTo(customerId);
        assertThat(capturedShipment.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(capturedShipment.status()).isEqualTo(ShipmentStatus.CREATED);

        ArgumentCaptor<ShipmentCreatedEvent> eventCaptor = ArgumentCaptor.forClass(ShipmentCreatedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ShipmentCreatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(capturedEvent.storeId()).isEqualTo(storeId);
        assertThat(capturedEvent.customerId()).isEqualTo(customerId);
        assertThat(capturedEvent.deliveryAddress()).isEqualTo(deliveryAddress);
        assertThat(capturedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should ship package, persist it, publish ShipmentShippedEvent and return ShipmentResponse")
    void should_ship_package_and_publish_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(1L);
        ShipPackageCommand command = new ShipPackageCommand(shipmentId);

        Shipment existingShipment = Shipment.reconstitute(
                shipmentId,
                new StoreId(10L),
                new CustomerId(20L),
                "123 Main Street, Springfield",
                ShipmentStatus.CREATED
        );

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(existingShipment));
        when(shipmentRepository.save(existingShipment)).thenReturn(existingShipment);

        // When
        ShipmentResponse response = shipmentService.shipPackage(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.shipmentId()).isEqualTo(shipmentId);
        assertThat(response.status()).isEqualTo(ShipmentStatus.SHIPPED);

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository).save(existingShipment);

        ArgumentCaptor<ShipmentShippedEvent> eventCaptor = ArgumentCaptor.forClass(ShipmentShippedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ShipmentShippedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.shipmentId()).isEqualTo(shipmentId);
        assertThat(capturedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw ShipmentNotFoundException when shipping non-existent shipment")
    void should_throw_exception_when_shipping_non_existent_shipment() {
        // Given
        ShipmentId shipmentId = new ShipmentId(999L);
        ShipPackageCommand command = new ShipPackageCommand(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> shipmentService.shipPackage(command))
                .isInstanceOf(ShipmentNotFoundException.class)
                .hasMessageContaining("999");

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should track shipment in transit, persist it, publish ShipmentInTransitEvent and return ShipmentResponse")
    void should_track_shipment_in_transit_and_publish_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(1L);
        TrackShipmentInTransitCommand command = new TrackShipmentInTransitCommand(shipmentId);

        Shipment existingShipment = Shipment.reconstitute(
                shipmentId,
                new StoreId(10L),
                new CustomerId(20L),
                "123 Main Street, Springfield",
                ShipmentStatus.SHIPPED
        );

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(existingShipment));
        when(shipmentRepository.save(existingShipment)).thenReturn(existingShipment);

        // When
        ShipmentResponse response = shipmentService.trackShipmentInTransit(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.shipmentId()).isEqualTo(shipmentId);
        assertThat(response.status()).isEqualTo(ShipmentStatus.IN_TRANSIT);

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository).save(existingShipment);

        ArgumentCaptor<ShipmentInTransitEvent> eventCaptor = ArgumentCaptor.forClass(ShipmentInTransitEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ShipmentInTransitEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.shipmentId()).isEqualTo(shipmentId);
        assertThat(capturedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw ShipmentNotFoundException when tracking in transit for non-existent shipment")
    void should_throw_exception_when_tracking_in_transit_for_non_existent_shipment() {
        // Given
        ShipmentId shipmentId = new ShipmentId(999L);
        TrackShipmentInTransitCommand command = new TrackShipmentInTransitCommand(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> shipmentService.trackShipmentInTransit(command))
                .isInstanceOf(ShipmentNotFoundException.class)
                .hasMessageContaining("999");

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should deliver shipment, persist it, publish ShipmentDeliveredEvent and return ShipmentResponse")
    void should_deliver_shipment_and_publish_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(1L);
        DeliverShipmentCommand command = new DeliverShipmentCommand(shipmentId);

        Shipment existingShipment = Shipment.reconstitute(
                shipmentId,
                new StoreId(10L),
                new CustomerId(20L),
                "123 Main Street, Springfield",
                ShipmentStatus.IN_TRANSIT
        );

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(existingShipment));
        when(shipmentRepository.save(existingShipment)).thenReturn(existingShipment);

        // When
        ShipmentResponse response = shipmentService.deliverShipment(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.shipmentId()).isEqualTo(shipmentId);
        assertThat(response.status()).isEqualTo(ShipmentStatus.DELIVERED);

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository).save(existingShipment);

        ArgumentCaptor<ShipmentDeliveredEvent> eventCaptor = ArgumentCaptor.forClass(ShipmentDeliveredEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ShipmentDeliveredEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.shipmentId()).isEqualTo(shipmentId);
        assertThat(capturedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw ShipmentNotFoundException when delivering non-existent shipment")
    void should_throw_exception_when_delivering_non_existent_shipment() {
        // Given
        ShipmentId shipmentId = new ShipmentId(999L);
        DeliverShipmentCommand command = new DeliverShipmentCommand(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> shipmentService.deliverShipment(command))
                .isInstanceOf(ShipmentNotFoundException.class)
                .hasMessageContaining("999");

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should return ShipmentResponse when shipment exists by ID")
    void should_get_shipment_by_id() {
        // Given
        ShipmentId shipmentId = new ShipmentId(1L);
        GetShipmentQuery query = new GetShipmentQuery(shipmentId);

        Shipment existingShipment = Shipment.reconstitute(
                shipmentId,
                new StoreId(10L),
                new CustomerId(20L),
                "123 Main Street, Springfield",
                ShipmentStatus.CREATED
        );

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(existingShipment));

        // When
        ShipmentResponse response = shipmentService.getShipmentById(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.shipmentId()).isEqualTo(shipmentId);
        assertThat(response.storeId()).isEqualTo(new StoreId(10L));
        assertThat(response.customerId()).isEqualTo(new CustomerId(20L));
        assertThat(response.deliveryAddress()).isEqualTo("123 Main Street, Springfield");
        assertThat(response.status()).isEqualTo(ShipmentStatus.CREATED);

        verify(shipmentRepository).findById(shipmentId);
    }

    @Test
    @DisplayName("Should throw ShipmentNotFoundException when shipment not found by ID")
    void should_throw_exception_when_shipment_not_found() {
        // Given
        ShipmentId shipmentId = new ShipmentId(999L);
        GetShipmentQuery query = new GetShipmentQuery(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> shipmentService.getShipmentById(query))
                .isInstanceOf(ShipmentNotFoundException.class)
                .hasMessageContaining("999");

        verify(shipmentRepository).findById(shipmentId);
    }

    @Test
    @DisplayName("Should return list of ShipmentResponse for a given store")
    void should_list_shipments_by_store() {
        // Given
        StoreId storeId = new StoreId(10L);
        Shipment shipment1 = Shipment.reconstitute(
                new ShipmentId(1L),
                storeId,
                new CustomerId(20L),
                "123 Main Street",
                ShipmentStatus.CREATED
        );
        Shipment shipment2 = Shipment.reconstitute(
                new ShipmentId(2L),
                storeId,
                new CustomerId(21L),
                "456 Elm Street",
                ShipmentStatus.SHIPPED
        );

        when(shipmentRepository.findByStoreId(storeId)).thenReturn(List.of(shipment1, shipment2));

        // When
        List<ShipmentResponse> results = shipmentService.getShipmentsByStore(storeId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(results.get(0).storeId()).isEqualTo(storeId);
        assertThat(results.get(0).customerId()).isEqualTo(new CustomerId(20L));
        assertThat(results.get(0).status()).isEqualTo(ShipmentStatus.CREATED);

        assertThat(results.get(1).shipmentId()).isEqualTo(new ShipmentId(2L));
        assertThat(results.get(1).storeId()).isEqualTo(storeId);
        assertThat(results.get(1).customerId()).isEqualTo(new CustomerId(21L));
        assertThat(results.get(1).status()).isEqualTo(ShipmentStatus.SHIPPED);

        verify(shipmentRepository).findByStoreId(storeId);
    }

    @Test
    @DisplayName("Should return list of ShipmentResponse for a given customer")
    void should_list_shipments_by_customer() {
        // Given
        CustomerId customerId = new CustomerId(20L);
        Shipment shipment1 = Shipment.reconstitute(
                new ShipmentId(1L),
                new StoreId(10L),
                customerId,
                "123 Main Street",
                ShipmentStatus.CREATED
        );
        Shipment shipment2 = Shipment.reconstitute(
                new ShipmentId(2L),
                new StoreId(11L),
                customerId,
                "123 Main Street",
                ShipmentStatus.DELIVERED
        );

        when(shipmentRepository.findByCustomerId(customerId)).thenReturn(List.of(shipment1, shipment2));

        // When
        List<ShipmentResponse> results = shipmentService.getShipmentsByCustomer(customerId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(results.get(0).storeId()).isEqualTo(new StoreId(10L));
        assertThat(results.get(0).customerId()).isEqualTo(customerId);
        assertThat(results.get(0).status()).isEqualTo(ShipmentStatus.CREATED);

        assertThat(results.get(1).shipmentId()).isEqualTo(new ShipmentId(2L));
        assertThat(results.get(1).storeId()).isEqualTo(new StoreId(11L));
        assertThat(results.get(1).customerId()).isEqualTo(customerId);
        assertThat(results.get(1).status()).isEqualTo(ShipmentStatus.DELIVERED);

        verify(shipmentRepository).findByCustomerId(customerId);
    }

    @Test
    @DisplayName("Should return list of ShipmentResponse for a given status")
    void should_list_shipments_by_status() {
        // Given
        ShipmentStatus status = ShipmentStatus.IN_TRANSIT;
        Shipment shipment1 = Shipment.reconstitute(
                new ShipmentId(1L),
                new StoreId(10L),
                new CustomerId(20L),
                "123 Main Street",
                status
        );
        Shipment shipment2 = Shipment.reconstitute(
                new ShipmentId(2L),
                new StoreId(11L),
                new CustomerId(22L),
                "789 Oak Avenue",
                status
        );

        when(shipmentRepository.findByStatus(status)).thenReturn(List.of(shipment1, shipment2));

        // When
        List<ShipmentResponse> results = shipmentService.getShipmentsByStatus(status);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(results.get(0).storeId()).isEqualTo(new StoreId(10L));
        assertThat(results.get(0).customerId()).isEqualTo(new CustomerId(20L));
        assertThat(results.get(0).status()).isEqualTo(status);

        assertThat(results.get(1).shipmentId()).isEqualTo(new ShipmentId(2L));
        assertThat(results.get(1).storeId()).isEqualTo(new StoreId(11L));
        assertThat(results.get(1).customerId()).isEqualTo(new CustomerId(22L));
        assertThat(results.get(1).status()).isEqualTo(status);

        verify(shipmentRepository).findByStatus(status);
    }
}