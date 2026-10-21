package com.ecommerce.product.infrastructure;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductDetails;
import com.ecommerce.product.domain.ProductImage;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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

    @Test
    @DisplayName("should save and retrieve product with details json and image metadata")
    void should_save_and_retrieve_product_with_details_and_image() {
        // Given
        Product product = Product.create("Laptop Pro", new Money(new BigDecimal("1299.99")));
        ProductDetails details = ProductDetails.of("{\"brand\":\"Acme\",\"ram\":\"16GB\",\"storage\":\"512GB\"}");
        byte[] imageBytes = "fake-png-binary-content".getBytes(StandardCharsets.UTF_8);
        ProductImage image = ProductImage.of(imageBytes, "image/png", "laptop.png", "UTF-8");

        product.updateDetails(details);
        product.attachImage(image);

        // When
        Product savedProduct = productRepository.save(product);

        // Then
        assertThat(savedProduct.id()).isNotNull();
        assertThat(savedProduct.details()).isEqualTo(details);
        assertThat(savedProduct.image()).isNotNull();
        assertThat(savedProduct.image().content()).isEqualTo(imageBytes);
        assertThat(savedProduct.image().mimeType()).isEqualTo("image/png");
        assertThat(savedProduct.image().filename()).isEqualTo("laptop.png");
        assertThat(savedProduct.image().charset()).isEqualTo("UTF-8");

        Optional<Product> foundProduct = productRepository.findById(savedProduct.id());
        assertThat(foundProduct).isPresent();
        assertThat(foundProduct.get().details()).isEqualTo(details);
        assertThat(foundProduct.get().image()).isNotNull();
        assertThat(foundProduct.get().image().content()).isEqualTo(imageBytes);
        assertThat(foundProduct.get().image().mimeType()).isEqualTo("image/png");
        assertThat(foundProduct.get().image().filename()).isEqualTo("laptop.png");
        assertThat(foundProduct.get().image().charset()).isEqualTo("UTF-8");
    }
}