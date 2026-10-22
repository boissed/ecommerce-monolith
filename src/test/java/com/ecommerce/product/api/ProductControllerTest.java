package com.ecommerce.product.api;

import com.ecommerce.product.application.*;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.exception.ProductValidationException;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

    @Nested
    @DisplayName("GET /api/products/{id} - Get Product Details")
    class GetProductDetailsTests {

        @Test
        @DisplayName("API-3: should return 200 OK and product details when product exists")
        void should_return_200_and_product_details_when_product_exists() throws Exception {
            // Given
            Long productId = 1001L;
            ProductResponse responseDto = new ProductResponse(
                    new ProductId(productId),
                    "Wireless Mechanical Keyboard",
                    new Money(new BigDecimal("129.99")),
                    "{\"switch\":\"tactile\"}",
                    true,
                    "keyboard.png",
                    "image/png"
            );

            when(productService.getProduct(new GetProductQuery(new ProductId(productId))))
                    .thenReturn(responseDto);

            // When & Then
            mockMvc.perform(get("/api/products/{id}", productId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(productId))
                    .andExpect(jsonPath("$.name").value("Wireless Mechanical Keyboard"))
                    .andExpect(jsonPath("$.unitPrice").value(129.99))
                    .andExpect(jsonPath("$.detailsJson").value("{\"switch\":\"tactile\"}"))
                    .andExpect(jsonPath("$.hasImage").value(true))
                    .andExpect(jsonPath("$.imageFilename").value("keyboard.png"))
                    .andExpect(jsonPath("$.imageMimeType").value("image/png"));

            verify(productService).getProduct(new GetProductQuery(new ProductId(productId)));
        }

        @Test
        @DisplayName("API-4: should return 404 Not Found when product does not exist")
        void should_return_404_when_product_not_found() throws Exception {
            // Given
            Long nonExistentId = 9999L;
            when(productService.getProduct(new GetProductQuery(new ProductId(nonExistentId))))
                    .thenThrow(new ProductNotFoundException(new ProductId(nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/products/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value("Product not found with ID: " + nonExistentId));
        }
    }

    @Nested
    @DisplayName("PATCH /api/products/{id}/price - Change Product Price")
    class ChangeProductPriceTests {

        @Test
        @DisplayName("API-5: should return 204 No Content when changing product price successfully")
        void should_return_204_when_changing_product_price() throws Exception {
            // Given
            Long productId = 1001L;
            String requestBody = """
                    {
                        "unitPrice": 149.99
                    }
                    """;

            // When & Then
            mockMvc.perform(patch("/api/products/{id}/price", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNoContent());

            verify(productService).changeProductPrice(new ChangeProductPriceCommand(
                    new ProductId(productId),
                    new Money(new BigDecimal("149.99"))
            ));
        }

        @Test
        @DisplayName("API-6: should return 400 Bad Request when unitPrice is null")
        void should_return_400_when_unit_price_is_null() throws Exception {
            // Given
            Long productId = 1001L;
            String invalidRequestBody = "{}";

            // When & Then
            mockMvc.perform(patch("/api/products/{id}/price", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.unitPrice").value("Unit price cannot be null"));

            verify(productService, never()).changeProductPrice(any());
        }

        @Test
        @DisplayName("API-6: should return 400 Bad Request when unitPrice is zero or negative")
        void should_return_400_when_unit_price_is_not_positive() throws Exception {
            // Given
            Long productId = 1001L;
            String invalidRequestBody = """
                    {
                        "unitPrice": -10.00
                    }
                    """;

            // When & Then
            mockMvc.perform(patch("/api/products/{id}/price", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.unitPrice").value("Unit price must be positive"));

            verify(productService, never()).changeProductPrice(any());
        }
    }

    @Nested
    @DisplayName("PUT /api/products/{id}/details - Update Product Details")
    class UpdateProductDetailsTests {

        @Test
        @DisplayName("API-7: should return 204 No Content when updating product details successfully")
        void should_return_204_when_updating_product_details() throws Exception {
            // Given
            Long productId = 1001L;
            String detailsJson = "{\"switch\":\"linear\",\"connectivity\":\"wireless\"}";
            String requestBody = """
                    {
                        "detailsJson": "{\\"switch\\":\\"linear\\",\\"connectivity\\":\\"wireless\\"}"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/products/{id}/details", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNoContent());

            verify(productService).updateProductDetails(new UpdateProductDetailsCommand(
                    new ProductId(productId),
                    detailsJson
            ));
        }

        @Test
        @DisplayName("API-7: should return 204 No Content when clearing product details with null")
        void should_return_204_when_clearing_product_details() throws Exception {
            // Given
            Long productId = 1001L;
            String requestBody = """
                    {
                        "detailsJson": null
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/api/products/{id}/details", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNoContent());

            verify(productService).updateProductDetails(new UpdateProductDetailsCommand(
                    new ProductId(productId),
                    null
            ));
        }
    }

    @Nested
    @DisplayName("POST /api/products/{id}/image - Attach Product Image")
    class AttachProductImageTests {

        @Test
        @DisplayName("API-8: should return 204 No Content when uploading product image successfully")
        void should_return_204_when_uploading_product_image() throws Exception {
            // Given
            Long productId = 1001L;
            byte[] imageBytes = new byte[]{1, 2, 3, 4};
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "keyboard.png",
                    "image/png",
                    imageBytes
            );

            // When & Then
            mockMvc.perform(multipart("/api/products/{id}/image", productId)
                            .file(file))
                    .andExpect(status().isNoContent());

            verify(productService).attachProductImage(new AttachProductImageCommand(
                    new ProductId(productId),
                    imageBytes,
                    "image/png",
                    "keyboard.png",
                    StandardCharsets.UTF_8.name()
            ));
        }
    }

    @Nested
    @DisplayName("Domain Validation Exception Handling")
    class DomainValidationExceptionTests {

        @Test
        @DisplayName("API-9: should return 400 Bad Request when domain validation fails on update details")
        void should_return_400_when_domain_validation_fails() throws Exception {
            // Given
            Long productId = 1001L;
            String invalidJson = "invalid-json";
            String requestBody = """
                    {
                        "detailsJson": "invalid-json"
                    }
                    """;

            doThrow(new ProductValidationException("Product details must be valid JSON"))
                    .when(productService).updateProductDetails(new UpdateProductDetailsCommand(
                            new ProductId(productId),
                            invalidJson
                    ));

            // When & Then
            mockMvc.perform(put("/api/products/{id}/details", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.detail").value("Product details must be valid JSON"));
        }
    }
}
