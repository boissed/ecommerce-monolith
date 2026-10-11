package com.ecommerce.order.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataJpaOrderRepository extends JpaRepository<OrderJpaEntity, Long> {

    @Query("SELECT DISTINCT o FROM OrderJpaEntity o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<OrderJpaEntity> findByIdWithItems(@Param("id") Long id);

    Page<OrderJpaEntity> findByCustomerId(Long customerId, Pageable pageable);

    Page<OrderJpaEntity> findByCustomerIdAndOrderStatus(Long customerId, String orderStatus, Pageable pageable);
}
