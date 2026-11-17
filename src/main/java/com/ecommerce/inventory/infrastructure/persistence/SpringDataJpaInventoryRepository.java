package com.ecommerce.inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJpaInventoryRepository extends JpaRepository<InventoryJpaEntity, Long> {
}
