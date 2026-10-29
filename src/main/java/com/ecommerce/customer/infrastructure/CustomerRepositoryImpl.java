package com.ecommerce.customer.infrastructure;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.customer.infrastructure.persistence.CustomerJpaEntity;
import com.ecommerce.customer.infrastructure.persistence.SpringDataJpaCustomerRepository;
import com.ecommerce.shared.domain.CustomerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepository {

    private final SpringDataJpaCustomerRepository jpaRepository;

    @Override
    public Customer save(Customer customer) {
        CustomerJpaEntity entity = toJpaEntity(customer);
        CustomerJpaEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Customer> findById(CustomerId customerId) {
        if (customerId == null || customerId.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findById(customerId.value()).map(this::toDomain);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null) {
            return false;
        }
        return jpaRepository.existsByEmail(email);
    }

    private CustomerJpaEntity toJpaEntity(Customer customer) {
        CustomerJpaEntity entity = new CustomerJpaEntity();
        if (customer.id() != null) {
            entity.setId(customer.id().value());
        }
        entity.setEmail(customer.email());
        entity.setFullName(customer.fullName());
        return entity;
    }

    private Customer toDomain(CustomerJpaEntity entity) {
        return Customer.reconstitute(
                new CustomerId(entity.getId()),
                entity.getEmail(),
                entity.getFullName()
        );
    }
}
