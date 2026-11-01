package com.ecommerce.customer.api;

import com.ecommerce.customer.application.CustomerApplicationService;
import com.ecommerce.customer.application.CustomerResponse;
import com.ecommerce.customer.application.GetCustomerByEmailQuery;
import com.ecommerce.customer.application.GetCustomerByIdQuery;
import com.ecommerce.customer.application.RegisterCustomerCommand;
import com.ecommerce.customer.application.UpdateCustomerProfileCommand;
import com.ecommerce.customer.domain.exception.CustomerNotFoundException;
import com.ecommerce.customer.domain.exception.DuplicateCustomerEmailException;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.CustomerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerApplicationService customerService;

    @Nested
    @DisplayName("POST /api/customers - Register Customer")
    class RegisterCustomerTests {

        @Test
        @DisplayName("API-1.1: should return 201 Created with id and Location header when request is valid")
        void should_return_201_when_register_customer_is_valid() throws Exception {
            // Given
            Long generatedId = 1L;
            when(customerService.registerCustomer(any(RegisterCustomerCommand.class)))
                    .thenReturn(new CustomerId(generatedId));

            String requestBody = """
                    {
                        "email": "john.doe@example.com",
                        "fullName": "John Doe"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/customers/" + generatedId))
                    .andExpect(jsonPath("$.id").value(generatedId));

            verify(customerService).registerCustomer(new RegisterCustomerCommand(
                    "john.doe@example.com",
                    "John Doe"
            ));
        }

        @Test
        @DisplayName("API-1.2: should return 400 Bad Request when email is blank")
        void should_return_400_when_email_is_blank() throws Exception {
            // Given
            String requestBody = """
                    {
                        "email": "",
                        "fullName": "John Doe"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.email").value("Email cannot be blank"));

            verify(customerService, never()).registerCustomer(any());
        }

        @Test
        @DisplayName("API-1.2: should return 400 Bad Request when email format is invalid")
        void should_return_400_when_email_is_invalid_format() throws Exception {
            // Given
            String requestBody = """
                    {
                        "email": "invalid-email-format",
                        "fullName": "John Doe"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.email").value("Email must be a valid format"));

            verify(customerService, never()).registerCustomer(any());
        }

        @Test
        @DisplayName("API-1.2: should return 400 Bad Request when full name is blank")
        void should_return_400_when_full_name_is_blank() throws Exception {
            // Given
            String requestBody = """
                    {
                        "email": "john.doe@example.com",
                        "fullName": ""
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.fullName").value("Full name cannot be blank"));

            verify(customerService, never()).registerCustomer(any());
        }

        @Test
        @DisplayName("API-1.3: should return 409 Conflict when registering with duplicate email")
        void should_return_409_when_registering_with_duplicate_email() throws Exception {
            // Given
            String email = "john.doe@example.com";
            when(customerService.registerCustomer(any(RegisterCustomerCommand.class)))
                    .thenThrow(new DuplicateCustomerEmailException("Customer with email " + email + " already exists"));

            String requestBody = """
                    {
                        "email": "john.doe@example.com",
                        "fullName": "John Doe"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Customer with email " + email + " already exists"));
        }
    }

    @Nested
    @DisplayName("GET /api/customers/{id} - Get Customer by ID")
    class GetCustomerByIdTests {

        @Test
        @DisplayName("API-2.1: should return 200 OK and customer details when customer exists")
        void should_get_customer_by_id_and_return_200_ok() throws Exception {
            // Given
            Long customerId = 1L;
            CustomerResponse customerResponse = new CustomerResponse(
                    new CustomerId(customerId),
                    "john.doe@example.com",
                    "John Doe"
            );

            when(customerService.getCustomerById(new GetCustomerByIdQuery(new CustomerId(customerId))))
                    .thenReturn(customerResponse);

            // When & Then
            mockMvc.perform(get("/api/customers/{id}", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(customerId))
                    .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                    .andExpect(jsonPath("$.fullName").value("John Doe"));

            verify(customerService).getCustomerById(new GetCustomerByIdQuery(new CustomerId(customerId)));
        }

        @Test
        @DisplayName("API-2.2: should return 404 Not Found when customer does not exist")
        void should_return_404_when_customer_not_found_by_id() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(customerService.getCustomerById(new GetCustomerByIdQuery(new CustomerId(nonExistentId))))
                    .thenThrow(new CustomerNotFoundException("Customer not found with ID: " + nonExistentId));

            // When & Then
            mockMvc.perform(get("/api/customers/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value("Customer not found with ID: " + nonExistentId));
        }
    }

    @Nested
    @DisplayName("GET /api/customers?email={email} - Get Customer by Email")
    class GetCustomerByEmailTests {

        @Test
        @DisplayName("API-2.3: should return 200 OK and customer details when customer exists by email")
        void should_get_customer_by_email_and_return_200_ok() throws Exception {
            // Given
            String email = "john.doe@example.com";
            CustomerResponse customerResponse = new CustomerResponse(
                    new CustomerId(1L),
                    email,
                    "John Doe"
            );

            when(customerService.getCustomerByEmail(new GetCustomerByEmailQuery(email)))
                    .thenReturn(customerResponse);

            // When & Then
            mockMvc.perform(get("/api/customers")
                            .param("email", email))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.fullName").value("John Doe"));

            verify(customerService).getCustomerByEmail(new GetCustomerByEmailQuery(email));
        }

        @Test
        @DisplayName("API-2.4: should return 404 Not Found when customer not found by email")
        void should_return_404_when_customer_not_found_by_email() throws Exception {
            // Given
            String nonExistentEmail = "notfound@example.com";
            when(customerService.getCustomerByEmail(new GetCustomerByEmailQuery(nonExistentEmail)))
                    .thenThrow(new CustomerNotFoundException("Customer with email " + nonExistentEmail + " not found"));

            // When & Then
            mockMvc.perform(get("/api/customers")
                            .param("email", nonExistentEmail))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value("Customer with email " + nonExistentEmail + " not found"));
        }
    }

    @Nested
    @DisplayName("PUT /api/customers/{id} - Update Customer Profile")
    class UpdateCustomerProfileTests {

        @Test
        @DisplayName("API-3.1: should return 204 No Content when updating customer profile successfully")
        void should_update_customer_profile_and_return_204_no_content() throws Exception {
            // Given
            Long customerId = 1L;
            String requestBody = """
                    {
                        "email": "john.updated@example.com",
                        "fullName": "John Updated"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNoContent());

            verify(customerService).updateCustomerProfile(new UpdateCustomerProfileCommand(
                    new CustomerId(customerId),
                    "john.updated@example.com",
                    "John Updated"
            ));
        }

        @Test
        @DisplayName("API-3.2: should return 400 Bad Request when updating profile with blank email")
        void should_return_400_when_updating_profile_with_blank_email() throws Exception {
            // Given
            Long customerId = 1L;
            String requestBody = """
                    {
                        "email": "",
                        "fullName": "John Updated"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.email").value("Email cannot be blank"));

            verify(customerService, never()).updateCustomerProfile(any());
        }

        @Test
        @DisplayName("API-3.2: should return 400 Bad Request when updating profile with invalid email format")
        void should_return_400_when_updating_profile_with_invalid_email_format() throws Exception {
            // Given
            Long customerId = 1L;
            String requestBody = """
                    {
                        "email": "invalid-email-format",
                        "fullName": "John Updated"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.email").value("Email must be a valid format"));

            verify(customerService, never()).updateCustomerProfile(any());
        }

        @Test
        @DisplayName("API-3.2: should return 400 Bad Request when updating profile with blank full name")
        void should_return_400_when_updating_profile_with_blank_full_name() throws Exception {
            // Given
            Long customerId = 1L;
            String requestBody = """
                    {
                        "email": "john.updated@example.com",
                        "fullName": ""
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.fullName").value("Full name cannot be blank"));

            verify(customerService, never()).updateCustomerProfile(any());
        }

        @Test
        @DisplayName("API-3.3: should return 404 Not Found when updating non-existent customer profile")
        void should_return_404_when_updating_missing_customer() throws Exception {
            // Given
            Long nonExistentId = 999L;
            UpdateCustomerProfileCommand command = new UpdateCustomerProfileCommand(
                    new CustomerId(nonExistentId),
                    "john.updated@example.com",
                    "John Updated"
            );

            doThrow(new CustomerNotFoundException("Customer not found with ID: " + nonExistentId))
                    .when(customerService).updateCustomerProfile(command);

            String requestBody = """
                    {
                        "email": "john.updated@example.com",
                        "fullName": "John Updated"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", nonExistentId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value("Customer not found with ID: " + nonExistentId));
        }

        @Test
        @DisplayName("API-3.4: should return 409 Conflict when updating profile with duplicate email")
        void should_return_409_when_updating_profile_with_duplicate_email() throws Exception {
            // Given
            Long customerId = 1L;
            String duplicateEmail = "existing@example.com";
            UpdateCustomerProfileCommand command = new UpdateCustomerProfileCommand(
                    new CustomerId(customerId),
                    duplicateEmail,
                    "John Updated"
            );

            doThrow(new DuplicateCustomerEmailException("Customer with email " + duplicateEmail + " already exists"))
                    .when(customerService).updateCustomerProfile(command);

            String requestBody = """
                    {
                        "email": "existing@example.com",
                        "fullName": "John Updated"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/customers/{id}", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Customer with email " + duplicateEmail + " already exists"));
        }
    }
}