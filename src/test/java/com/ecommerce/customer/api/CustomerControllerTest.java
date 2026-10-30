package com.ecommerce.customer.api;

import com.ecommerce.customer.application.CustomerApplicationService;
import com.ecommerce.customer.application.RegisterCustomerCommand;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        @DisplayName("API-1: should return 201 Created with id and Location header when request is valid")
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
    }
}