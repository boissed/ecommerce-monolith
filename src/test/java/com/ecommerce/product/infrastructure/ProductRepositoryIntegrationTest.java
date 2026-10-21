package com.ecommerce.product.infrastructure;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ProductRepositoryImpl.class)
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    @DisplayName("should save new product and return with database generated id")
    void should_save_new_product_and_return_with_generated_id() {
        // Given
        Product newProduct = Product.create("Test Product", new Money(new BigDecimal("19.99")));

        // When
        Product savedProduct = productRepository.save(newProduct);

        // Then
        assertThat(savedProduct.id()).isNotNull();
        assertThat(savedProduct.id().value()).isPositive();
        assertThat(savedProduct.name()).isEqualTo("Test Product");
        assertThat(savedProduct.unitPrice()).isEqualTo(new Money(new BigDecimal("19.99")));

        Optional<Product> foundProduct = productRepository.findById(savedProduct.id());
        assertThat(foundProduct).isPresent();
        assertThat(foundProduct.get().id()).isEqualTo(savedProduct.id());
        assertThat(foundProduct.get().name()).isEqualTo("Test Product");
        assertThat(foundProduct.get().unitPrice()).isEqualTo(new Money(new BigDecimal("19.99")));
    }
}
