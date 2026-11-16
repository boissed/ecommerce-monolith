package com.ecommerce.inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataJpaStoreRepository extends JpaRepository<StoreJpaEntity, Long> {
    Optional<StoreJpaEntity> findByStoreName(String storeName);
    boolean existsByStoreName(String storeName);
}
