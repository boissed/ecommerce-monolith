package com.ecommerce.customer.domain;

import com.ecommerce.shared.domain.CustomerId;

import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(CustomerId customerId);
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
}
