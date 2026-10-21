package com.ecommerce.product.infrastructure;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductDetails;
import com.ecommerce.product.domain.ProductImage;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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

    @Test
    @DisplayName("should update existing product price, details, and remove image")
    void should_update_existing_product() {
        // Given - Create and save initial product with details and image
        Product product = Product.create("Mechanical Keyboard", new Money(new BigDecimal("99.99")));
        product.updateDetails(ProductDetails.of("{\"switches\":\"Blue\"}"));
        byte[] originalImage = "old-image-bytes".getBytes(StandardCharsets.UTF_8);
        product.attachImage(ProductImage.of(originalImage, "image/jpeg", "keyboard.jpg", "UTF-8"));

        Product savedProduct = productRepository.save(product);

        // When - Modify price, details, and remove image
        savedProduct.changePrice(new Money(new BigDecimal("79.99")));
        savedProduct.updateDetails(ProductDetails.of("{\"switches\":\"Brown\",\"backlight\":\"RGB\"}"));
        savedProduct.removeImage();

        Product updatedProduct = productRepository.save(savedProduct);

        // Then
        assertThat(updatedProduct.id()).isEqualTo(savedProduct.id());
        assertThat(updatedProduct.unitPrice()).isEqualTo(new Money(new BigDecimal("79.99")));
        assertThat(updatedProduct.details()).isEqualTo(ProductDetails.of("{\"switches\":\"Brown\",\"backlight\":\"RGB\"}"));
        assertThat(updatedProduct.image()).isNull();

        Optional<Product> reloaded = productRepository.findById(savedProduct.id());
        assertThat(reloaded).isPresent();
        assertThat(reloaded.get().id()).isEqualTo(savedProduct.id());
        assertThat(reloaded.get().unitPrice()).isEqualTo(new Money(new BigDecimal("79.99")));
        assertThat(reloaded.get().details()).isEqualTo(ProductDetails.of("{\"switches\":\"Brown\",\"backlight\":\"RGB\"}"));
        assertThat(reloaded.get().image()).isNull();
    }

    @Test
    @DisplayName("should find product by id when exists")
    void should_find_product_by_id() {
        // Given
        Product product = Product.create("Wireless Mouse", new Money(new BigDecimal("29.99")));
        Product saved = productRepository.save(product);

        // When
        Optional<Product> result = productRepository.findById(saved.id());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().id()).isEqualTo(saved.id());
        assertThat(result.get().name()).isEqualTo("Wireless Mouse");
        assertThat(result.get().unitPrice()).isEqualTo(new Money(new BigDecimal("29.99")));
    }

    @Test
    @DisplayName("should return empty optional when product id does not exist or is null")
    void should_return_empty_when_product_not_found() {
        // Given
        ProductId nonExistentId = new ProductId(999_999_999L);

        // When
        Optional<Product> result = productRepository.findById(nonExistentId);
        Optional<Product> nullResult = productRepository.findById(null);

        // Then
        assertThat(result).isEmpty();
        assertThat(nullResult).isEmpty();
    }

    @Test
    @DisplayName("should find all products matching list of ids and handle empty or null collections")
    void should_find_all_products_by_ids() {
        // Given
        Product product1 = productRepository.save(Product.create("Gaming Monitor",
                new Money(new BigDecimal("349.99"))));
        Product product2 = productRepository.save(Product.create("USB-C Cable",
                new Money(new BigDecimal("12.50"))));
        Product product3 = productRepository.save(Product.create("Webcam HD",
                new Money(new BigDecimal("69.00"))));

        List<ProductId> targetIds = List.of(product1.id(), product3.id(), new ProductId(888_888L));

        // When - Query with List
        List<Product> foundList = productRepository.findAllById(targetIds);

        // When - Query with Set (testing Iterable contract)
        List<Product> foundSet = productRepository.findAllById(Set.of(product1.id(), product2.id()));

        // When - Query with null and empty
        List<Product> emptyResult = productRepository.findAllById(List.of());
        List<Product> nullResult = productRepository.findAllById(null);

        // Then
        assertThat(foundList).hasSize(2)
                .extracting(Product::id)
                .containsExactlyInAnyOrder(product1.id(), product3.id());

        assertThat(foundSet).hasSize(2)
                .extracting(Product::id)
                .containsExactlyInAnyOrder(product1.id(), product2.id());

        assertThat(emptyResult).isEmpty();
        assertThat(nullResult).isEmpty();
    }
}