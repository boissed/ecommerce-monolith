package com.ecommerce.shipping.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataJpaShipmentRepository extends JpaRepository<ShipmentJpaEntity, Long> {
    List<ShipmentJpaEntity> findByStoreId(Long storeId);
    List<ShipmentJpaEntity> findByCustomerId(Long customerId);
    List<ShipmentJpaEntity> findByStatus(String status);
}
