package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentRepository;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.event.ShipmentCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
}
