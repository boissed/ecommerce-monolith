package com.ecommerce.product.api;

import com.ecommerce.product.application.CreateProductCommand;
import com.ecommerce.product.application.ProductApplicationService;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductApplicationService productService;

    @Nested
    @DisplayName("POST /api/products - Create Product")
    class CreateProductTests {

        @Test
        @DisplayName("API-1: should return 201 Created with productId and Location header when request is valid")
        void should_return_201_when_create_product_is_valid() throws Exception {
            // Given
            Long generatedId = 1001L;
            when(productService.createProduct(any(CreateProductCommand.class)))
                    .thenReturn(new ProductId(generatedId));

            String requestBody = """
                    {
                        "name": "Wireless Mechanical Keyboard",
                        "unitPrice": 129.99,
                        "detailsJson": "{\\"switch\\":\\"tactile\\"}"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/products/" + generatedId))
                    .andExpect(jsonPath("$.productId").value(generatedId));

            verify(productService).createProduct(new CreateProductCommand(
                    "Wireless Mechanical Keyboard",
                    new Money(new BigDecimal("129.99")),
                    "{\"switch\":\"tactile\"}"
            ));
        }

        @Test
        @DisplayName("API-2: should return 400 Bad Request when name is blank")
        void should_return_400_when_name_is_blank() throws Exception {
            // Given
            String invalidRequestBody = """
                    {
                        "name": "",
                        "unitPrice": 129.99
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.name").value("Product name cannot be blank"));

            verify(productService, never()).createProduct(any());
        }

        @Test
        @DisplayName("API-2: should return 400 Bad Request when unitPrice is null")
        void should_return_400_when_unit_price_is_null() throws Exception {
            // Given
            String invalidRequestBody = """
                    {
                        "name": "Wireless Mechanical Keyboard"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.unitPrice").value("Unit price cannot be null"));

            verify(productService, never()).createProduct(any());
        }

        @Test
        @DisplayName("API-2: should return 400 Bad Request when unitPrice is not positive")
        void should_return_400_when_unit_price_is_not_positive() throws Exception {
            // Given
            String invalidRequestBody = """
                    {
                        "name": "Wireless Mechanical Keyboard",
                        "unitPrice": 0.00
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.unitPrice").value("Unit price must be positive"));

            verify(productService, never()).createProduct(any());
        }
    }
}
