package com.ecommerce.shipping.infrastructure;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentRepository;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.infrastructure.persistence.ShipmentJpaEntity;
import com.ecommerce.shipping.infrastructure.persistence.SpringDataJpaShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShipmentRepositoryImpl implements ShipmentRepository {

    private final SpringDataJpaShipmentRepository jpaRepository;

    @Override
    public Shipment save(Shipment shipment) {
        ShipmentJpaEntity entity = toEntity(shipment);
        ShipmentJpaEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Shipment> findById(ShipmentId id) {
        if (id == null || id.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public List<Shipment> findByStoreId(StoreId storeId) {
        if (storeId == null || storeId.value() == null) {
            return List.of();
        }
        return jpaRepository.findByStoreId(storeId.value()).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Shipment> findByCustomerId(CustomerId customerId) {
        if (customerId == null || customerId.value() == null) {
            return List.of();
        }
        return jpaRepository.findByCustomerId(customerId.value()).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Shipment> findByStatus(ShipmentStatus status) {
        if (status == null) {
            return List.of();
        }
        String statusString = toDbStatus(status);
        return jpaRepository.findByStatus(statusString).stream()
                .map(this::toDomain)
                .toList();
    }

    private ShipmentJpaEntity toEntity(Shipment shipment) {
        return ShipmentJpaEntity.builder()
                .id(shipment.id() != null ? shipment.id().value() : null)
                .storeId(shipment.storeId().value())
                .customerId(shipment.customerId().value())
                .deliveryAddress(shipment.deliveryAddress())
                .status(toDbStatus(shipment.status()))
                .build();
    }

    private Shipment toDomain(ShipmentJpaEntity entity) {
        return Shipment.reconstitute(
                new ShipmentId(entity.getId()),
                new StoreId(entity.getStoreId()),
                new CustomerId(entity.getCustomerId()),
                entity.getDeliveryAddress(),
                fromDbStatus(entity.getStatus())
        );
    }

    private String toDbStatus(ShipmentStatus status) {
        if (status == ShipmentStatus.IN_TRANSIT) {
            return "IN-TRANSIT";
        }
        return status.name();
    }

    private ShipmentStatus fromDbStatus(String status) {
        if ("IN-TRANSIT".equalsIgnoreCase(status)) {
            return ShipmentStatus.IN_TRANSIT;
        }
        return ShipmentStatus.valueOf(status);
    }
}