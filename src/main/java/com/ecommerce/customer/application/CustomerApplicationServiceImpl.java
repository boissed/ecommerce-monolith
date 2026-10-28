package com.ecommerce.customer.application;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.customer.domain.CustomerRepository;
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
        customerRepository.existsByEmail(command.email());
        Customer customer = Customer.create(command.email(), command.fullName());
        Customer savedCustomer = customerRepository.save(customer);
        return savedCustomer.id();
    }
}
