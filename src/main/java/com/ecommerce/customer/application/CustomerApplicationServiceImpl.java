package com.ecommerce.customer.application;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.customer.domain.exception.CustomerNotFoundException;
import com.ecommerce.customer.domain.exception.DuplicateCustomerEmailException;
import com.ecommerce.shared.domain.CustomerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerApplicationServiceImpl implements CustomerApplicationService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public CustomerId registerCustomer(RegisterCustomerCommand command) {
        if (customerRepository.existsByEmail(command.email())) {
            throw new DuplicateCustomerEmailException("Customer email already exists: " + command.email());
        }

        Customer customer = Customer.create(command.email(), command.fullName());
        Customer savedCustomer = customerRepository.save(customer);
        return savedCustomer.id();
    }

    @Override
    public CustomerResponse getCustomerById(GetCustomerByIdQuery query) {
        Customer customer = customerRepository.findById(query.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + query.customerId().value()));
        return CustomerResponse.from(customer);
    }

    @Override
    public CustomerResponse getCustomerByEmail(GetCustomerByEmailQuery query) {
        Customer customer = customerRepository.findByEmail(query.email())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + query.email()));
        return CustomerResponse.from(customer);
    }

    @Override
    @Transactional
    public void updateCustomerProfile(UpdateCustomerProfileCommand command) {
        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + command.customerId().value()));

        if (!customer.email().equals(command.email()) && customerRepository.existsByEmail(command.email())) {
            throw new DuplicateCustomerEmailException("Customer email already exists: " + command.email());
        }

        customer.updateProfile(command.email(), command.fullName());
        customerRepository.save(customer);
    }
}