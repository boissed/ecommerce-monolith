package com.ecommerce.customer.infrastructure;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.shared.domain.CustomerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(CustomerRepositoryImpl.class)
class CustomerRepositoryIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    @DisplayName("should save customer and return with database generated id")
    void should_save_customer() {
        // Given
        Customer newCustomer = Customer.create("john.doe@example.com", "John Doe");

        // When
        Customer savedCustomer = customerRepository.save(newCustomer);

        // Then
        assertThat(savedCustomer.id()).isNotNull();
        assertThat(savedCustomer.id().value()).isPositive();
        assertThat(savedCustomer.email()).isEqualTo("john.doe@example.com");
        assertThat(savedCustomer.fullName()).isEqualTo("John Doe");

        Optional<Customer> foundCustomer = customerRepository.findById(savedCustomer.id());
        assertThat(foundCustomer).isPresent();
        assertThat(foundCustomer.get().id()).isEqualTo(savedCustomer.id());
        assertThat(foundCustomer.get().email()).isEqualTo("john.doe@example.com");
        assertThat(foundCustomer.get().fullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("should find customer by id when exists")
    void should_find_customer_by_id() {
        // Given
        Customer customer = Customer.create("jane.doe@example.com", "Jane Doe");
        Customer saved = customerRepository.save(customer);

        // When
        Optional<Customer> result = customerRepository.findById(saved.id());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().id()).isEqualTo(saved.id());
        assertThat(result.get().email()).isEqualTo("jane.doe@example.com");
        assertThat(result.get().fullName()).isEqualTo("Jane Doe");
    }

    @Test
    @DisplayName("should return empty optional when customer id does not exist or is null")
    void should_return_empty_when_customer_id_is_null() {
        // Given
        CustomerId nonExistentId = new CustomerId(999_999_999L);

        // When
        Optional<Customer> resultNonExistent = customerRepository.findById(nonExistentId);
        Optional<Customer> resultNull = customerRepository.findById(null);

        // Then
        assertThat(resultNonExistent).isEmpty();
        assertThat(resultNull).isEmpty();
    }

    @Test
    @DisplayName("should find customer by email when exists and return empty when not found or email is null")
    void should_find_customer_by_email() {
        // Given
        Customer customer = Customer.create("alice.smith@example.com", "Alice Smith");
        Customer saved = customerRepository.save(customer);

        // When
        Optional<Customer> found = customerRepository.findByEmail("alice.smith@example.com");
        Optional<Customer> notFound = customerRepository.findByEmail("missing@example.com");
        Optional<Customer> nullResult = customerRepository.findByEmail(null);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().id()).isEqualTo(saved.id());
        assertThat(found.get().email()).isEqualTo("alice.smith@example.com");
        assertThat(found.get().fullName()).isEqualTo("Alice Smith");

        assertThat(notFound).isEmpty();
        assertThat(nullResult).isEmpty();
    }

    @Test
    @DisplayName("should check customer exists by email and return false when not found or email is null")
    void should_check_customer_exists_by_email() {
        // Given
        Customer customer = Customer.create("bob.jones@example.com", "Bob Jones");
        customerRepository.save(customer);

        // When
        boolean exists = customerRepository.existsByEmail("bob.jones@example.com");
        boolean doesNotExist = customerRepository.existsByEmail("nonexistent@example.com");
        boolean nullExists = customerRepository.existsByEmail(null);

        // Then
        assertThat(exists).isTrue();
        assertThat(doesNotExist).isFalse();
        assertThat(nullExists).isFalse();
    }
}
