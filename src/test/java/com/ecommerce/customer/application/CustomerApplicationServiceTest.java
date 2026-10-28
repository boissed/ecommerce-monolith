package com.ecommerce.customer.application;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.customer.domain.exception.CustomerNotFoundException;
import com.ecommerce.customer.domain.exception.DuplicateCustomerEmailException;
import com.ecommerce.shared.domain.CustomerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Customer Application Service - Unit Tests")
class CustomerApplicationServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerApplicationService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerApplicationServiceImpl(customerRepository);
    }

    @Test
    @DisplayName("Should register customer successfully and return assigned CustomerId")
    void should_register_customer() {
        // Given
        RegisterCustomerCommand command = new RegisterCustomerCommand(
                "john.doe@example.com",
                "John Doe"
        );

        CustomerId generatedId = new CustomerId(1L);

        when(customerRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customerToSave = invocation.getArgument(0);
            return Customer.reconstitute(
                    generatedId,
                    customerToSave.email(),
                    customerToSave.fullName()
            );
        });

        // When
        CustomerId actualId = customerService.registerCustomer(command);

        // Then
        assertThat(actualId).isEqualTo(generatedId);

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());

        Customer savedCustomer = customerCaptor.getValue();
        assertThat(savedCustomer.id()).isNull();
        assertThat(savedCustomer.email()).isEqualTo("john.doe@example.com");
        assertThat(savedCustomer.fullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should throw exception when registering with existing email")
    void should_throw_exception_when_registering_with_existing_email() {
        // Given
        RegisterCustomerCommand command = new RegisterCustomerCommand(
                "john.doe@example.com",
                "John Doe"
        );

        when(customerRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> customerService.registerCustomer(command))
                .isInstanceOf(DuplicateCustomerEmailException.class)
                .hasMessage("Customer email already exists: john.doe@example.com");

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should get customer by ID")
    void should_get_customer_by_id() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        Customer customer = Customer.reconstitute(
                customerId,
                "john.doe@example.com",
                "John Doe"
        );

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        GetCustomerByIdQuery query = new GetCustomerByIdQuery(customerId);

        // When
        CustomerResponse response = customerService.getCustomerById(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(customerId);
        assertThat(response.email()).isEqualTo("john.doe@example.com");
        assertThat(response.fullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should throw exception when customer ID is not found")
    void should_throw_exception_when_customer_id_not_found() {
        // Given
        CustomerId customerId = new CustomerId(999L);
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        GetCustomerByIdQuery query = new GetCustomerByIdQuery(customerId);

        // When & Then
        assertThatThrownBy(() -> customerService.getCustomerById(query))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer not found with ID: 999");
    }

    @Test
    @DisplayName("Should get customer by email")
    void should_get_customer_by_email() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        Customer customer = Customer.reconstitute(
                customerId,
                "john.doe@example.com",
                "John Doe"
        );

        when(customerRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(customer));

        GetCustomerByEmailQuery query = new GetCustomerByEmailQuery("john.doe@example.com");

        // When
        CustomerResponse response = customerService.getCustomerByEmail(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(customerId);
        assertThat(response.email()).isEqualTo("john.doe@example.com");
        assertThat(response.fullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should throw exception when customer email is not found")
    void should_throw_exception_when_customer_email_not_found() {
        // Given
        String email = "missing.customer@example.com";
        when(customerRepository.findByEmail(email)).thenReturn(Optional.empty());

        GetCustomerByEmailQuery query = new GetCustomerByEmailQuery(email);

        // When & Then
        assertThatThrownBy(() -> customerService.getCustomerByEmail(query))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer not found with email: missing.customer@example.com");
    }

    @Test
    @DisplayName("Should update customer profile")
    void should_update_customer_profile() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        Customer customer = Customer.reconstitute(
                customerId,
                "john.doe@example.com",
                "John Doe"
        );

        UpdateCustomerProfileCommand command = new UpdateCustomerProfileCommand(
                customerId,
                "john.updated@example.com",
                "John Updated"
        );

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail("john.updated@example.com")).thenReturn(false);

        // When
        customerService.updateCustomerProfile(command);

        // Then
        assertThat(customer.email()).isEqualTo("john.updated@example.com");
        assertThat(customer.fullName()).isEqualTo("John Updated");
        verify(customerRepository).save(customer);
    }

    @Test
    @DisplayName("Should throw exception when updating missing customer")
    void should_throw_exception_when_updating_missing_customer() {
        // Given
        CustomerId customerId = new CustomerId(999L);
        UpdateCustomerProfileCommand command = new UpdateCustomerProfileCommand(
                customerId,
                "missing.customer@example.com",
                "Missing Customer"
        );

        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.updateCustomerProfile(command))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer not found with ID: 999");

        verify(customerRepository, never()).existsByEmail(any());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when updating profile with existing email")
    void should_throw_exception_when_updating_profile_with_existing_email() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        Customer customer = Customer.reconstitute(
                customerId,
                "john.doe@example.com",
                "John Doe"
        );

        UpdateCustomerProfileCommand command = new UpdateCustomerProfileCommand(
                customerId,
                "jane.doe@example.com",
                "John Updated"
        );

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail("jane.doe@example.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> customerService.updateCustomerProfile(command))
                .isInstanceOf(DuplicateCustomerEmailException.class)
                .hasMessage("Customer email already exists: jane.doe@example.com");

        assertThat(customer.email()).isEqualTo("john.doe@example.com");
        assertThat(customer.fullName()).isEqualTo("John Doe");
        verify(customerRepository, never()).save(any(Customer.class));
    }
}

