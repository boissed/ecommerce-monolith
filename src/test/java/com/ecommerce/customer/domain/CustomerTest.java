package com.ecommerce.customer.domain;

import com.ecommerce.customer.domain.exception.CustomerValidationException;
import com.ecommerce.shared.domain.CustomerId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    @Test
    void should_create_customer_with_valid_attributes() {
        Customer customer = Customer.create("john.doe@example.com", "John Doe");

        assertThat(customer.id()).isNull();
        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
    }

    @Test
    void should_create_customer_with_pre_assigned_id() {
        CustomerId customerId = new CustomerId(1L);

        Customer customer = Customer.create(customerId, "john.doe@example.com", "John Doe");

        assertThat(customer.id()).isEqualTo(customerId);
        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
    }

    @Test
    void should_reconstitute_customer() {
        CustomerId customerId = new CustomerId(1L);

        Customer customer = Customer.reconstitute(customerId, "john.doe@example.com", "John Doe");

        assertThat(customer.id()).isEqualTo(customerId);
        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
    }

    @Test
    void should_throw_exception_when_reconstituting_with_null_id() {
        assertThatThrownBy(() -> Customer.reconstitute(null, "john.doe@example.com", "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Customer ID cannot be null when reconstituting");
    }

    @Test
    void should_throw_exception_when_email_is_invalid() {
        assertThatThrownBy(() -> Customer.create(null, "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("", "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("   ", "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("invalid-email", "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address format is invalid");

        assertThatThrownBy(() -> Customer.create("john.doe@", "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address format is invalid");

        assertThatThrownBy(() -> Customer.create("john.doe@example.com".repeat(20), "John Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address cannot exceed 255 characters");
    }

    @Test
    void should_throw_exception_when_full_name_is_invalid() {
        assertThatThrownBy(() -> Customer.create("john.doe@example.com", null))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Full name cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("john.doe@example.com", ""))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Full name cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("john.doe@example.com", "   "))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Full name cannot be null or blank");

        assertThatThrownBy(() -> Customer.create("john.doe@example.com", "A".repeat(256)))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Full name cannot exceed 255 characters");
    }

    @Test
    void should_update_customer_profile() {
        Customer customer = Customer.create("john.doe@example.com", "John Doe");

        customer.updateProfile("jane.doe@example.com", "Jane Doe");

        assertThat(customer.email()).isEqualTo("jane.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("Jane Doe");
    }

    @Test
    void should_throw_exception_when_updating_profile_with_invalid_attributes() {
        Customer customer = Customer.create("john.doe@example.com", "John Doe");

        assertThatThrownBy(() -> customer.updateProfile("invalid-email", "Jane Doe"))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Email address format is invalid");

        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");

        assertThatThrownBy(() -> customer.updateProfile("jane.doe@example.com", ""))
                .isInstanceOf(CustomerValidationException.class)
                .hasMessage("Full name cannot be null or blank");

        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
    }

    @Test
    void should_verify_customer_equality() {
        CustomerId customerId = new CustomerId(1L);

        Customer customer = Customer.create(customerId, "john.doe@example.com", "John Doe");
        Customer sameCustomer = Customer.create(customerId, "john.updated@example.com", "John Updated");
        Customer differentCustomer = Customer.create(new CustomerId(2L), "jane.doe@example.com", "Jane Doe");

        assertThat(customer).isEqualTo(sameCustomer);
        assertThat(customer).hasSameHashCodeAs(sameCustomer);
        assertThat(customer).isNotEqualTo(differentCustomer);

        Customer newCustomer = Customer.create("new.customer@example.com", "New Customer");
        Customer anotherNewCustomer = Customer.create("new.customer@example.com", "New Customer");

        assertThat(newCustomer).isEqualTo(newCustomer);
        assertThat(newCustomer).isNotEqualTo(anotherNewCustomer);
    }
}