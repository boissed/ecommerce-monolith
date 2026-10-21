package com.ecommerce.product.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJpaProductRepository extends JpaRepository<ProductJpaEntity, Long> {
}
