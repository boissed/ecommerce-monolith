package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentRepository;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.event.ShipmentCreatedEvent;
import com.ecommerce.shipping.domain.event.ShipmentDeliveredEvent;
import com.ecommerce.shipping.domain.event.ShipmentInTransitEvent;
import com.ecommerce.shipping.domain.event.ShipmentShippedEvent;
import com.ecommerce.shipping.domain.exception.ShipmentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShipmentApplicationServiceImpl implements ShipmentApplicationService {

    private final ShipmentRepository shipmentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public ShipmentResponse createShipment(CreateShipmentCommand command) {
        Shipment shipment = Shipment.create(
                command.storeId(),
                command.customerId(),
                command.deliveryAddress()
        );

        Shipment savedShipment = shipmentRepository.save(shipment);

        eventPublisher.publishEvent(new ShipmentCreatedEvent(
                savedShipment.id(),
                savedShipment.storeId(),
                savedShipment.customerId(),
                savedShipment.deliveryAddress(),
                Instant.now()
        ));

        return ShipmentResponse.from(savedShipment);
    }

    @Override
    public ShipmentResponse shipPackage(ShipPackageCommand command) {
        Shipment shipment = shipmentRepository.findById(command.shipmentId())
                .orElseThrow(() -> new ShipmentNotFoundException(command.shipmentId()));

        shipment.markAsShipped();
        Shipment savedShipment = shipmentRepository.save(shipment);

        eventPublisher.publishEvent(new ShipmentShippedEvent(
                savedShipment.id(),
                Instant.now()
        ));

        return ShipmentResponse.from(savedShipment);
    }

    @Override
    public ShipmentResponse trackShipmentInTransit(TrackShipmentInTransitCommand command) {
        Shipment shipment = shipmentRepository.findById(command.shipmentId())
                .orElseThrow(() -> new ShipmentNotFoundException(command.shipmentId()));

        shipment.markAsInTransit();
        Shipment savedShipment = shipmentRepository.save(shipment);

        eventPublisher.publishEvent(new ShipmentInTransitEvent(
                savedShipment.id(),
                Instant.now()
        ));

        return ShipmentResponse.from(savedShipment);
    }

    @Override
    public ShipmentResponse deliverShipment(DeliverShipmentCommand command) {
        Shipment shipment = shipmentRepository.findById(command.shipmentId())
                .orElseThrow(() -> new ShipmentNotFoundException(command.shipmentId()));

        shipment.markAsDelivered();
        Shipment savedShipment = shipmentRepository.save(shipment);

        eventPublisher.publishEvent(new ShipmentDeliveredEvent(
                savedShipment.id(),
                Instant.now()
        ));

        return ShipmentResponse.from(savedShipment);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(GetShipmentQuery query) {
        Shipment shipment = shipmentRepository.findById(query.shipmentId())
                .orElseThrow(() -> new ShipmentNotFoundException(query.shipmentId()));

        return ShipmentResponse.from(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByStore(StoreId storeId) {
        return shipmentRepository.findByStoreId(storeId).stream()
                .map(ShipmentResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByCustomer(CustomerId customerId) {
        return shipmentRepository.findByCustomerId(customerId).stream()
                .map(ShipmentResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status) {
        return shipmentRepository.findByStatus(status).stream()
                .map(ShipmentResponse::from)
                .toList();
    }
}