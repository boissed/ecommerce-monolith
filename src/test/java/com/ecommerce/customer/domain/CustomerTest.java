package com.ecommerce.customer.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerTest {

    @Test
    void should_create_customer_with_valid_attributes() {
        Customer customer = Customer.create("john.doe@example.com", "John Doe");

        assertThat(customer.id()).isNull();
        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
    }
}