package com.ecommerce.product.application;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Application Service - Unit Tests")
class ProductApplicationServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductApplicationService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductApplicationServiceImpl(productRepository);
    }

    @Test
    @DisplayName("Should create product with details successfully and return assigned ProductId")
    void should_create_product_successfully() {
        // Given
        CreateProductCommand command = new CreateProductCommand(
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")),
                "{\"switch\": \"Cherry MX Brown\"}"
        );

        ProductId generatedId = new ProductId(100L);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product productToSave = invocation.getArgument(0);
            return Product.reconstitute(
                    generatedId,
                    productToSave.name(),
                    productToSave.unitPrice(),
                    productToSave.details(),
                    productToSave.image()
            );
        });

        // When
        ProductId actualId = productService.createProduct(command);

        // Then
        assertThat(actualId).isEqualTo(generatedId);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();
        assertThat(savedProduct.name()).isEqualTo("Mechanical Keyboard");
        assertThat(savedProduct.unitPrice()).isEqualTo(new Money(new BigDecimal("129.99")));
        assertThat(savedProduct.details()).isNotNull();
        assertThat(savedProduct.details().value()).isEqualTo("{\"switch\": \"Cherry MX Brown\"}");
    }
}