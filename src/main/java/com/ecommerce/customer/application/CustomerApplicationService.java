package com.ecommerce.customer.application;

import com.ecommerce.shared.domain.CustomerId;

public interface CustomerApplicationService {
    CustomerId registerCustomer(RegisterCustomerCommand command);
    CustomerResponse getCustomerById(GetCustomerByIdQuery query);
    CustomerResponse getCustomerByEmail(GetCustomerByEmailQuery query);
    void updateCustomerProfile(UpdateCustomerProfileCommand command);
}