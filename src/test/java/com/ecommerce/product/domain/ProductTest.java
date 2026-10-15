package com.ecommerce.product.domain;

import com.ecommerce.product.domain.exception.ProductValidationException;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Nested
    @DisplayName("Category 1: Product Creation & Identity")
    class ProductCreationTests {

        @Test
        @DisplayName("Rule 1.1: should create product with valid attributes")
        void should_create_product_with_valid_attributes() {
            // Arrange
            ProductId productId = new ProductId(1L);
            String name = "Wireless Mechanical Keyboard";
            Money price = new Money(new BigDecimal("129.99"));

            // Act
            Product product = Product.create(productId, name, price);

            // Assert
            assertThat(product).isNotNull();
            assertThat(product.id()).isEqualTo(productId);
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
            assertThat(product.details()).isNull();
            assertThat(product.image()).isNull();
        }

        @Test
        @DisplayName("Rule 1.1: should create transient product without id")
        void should_create_transient_product_without_id() {
            // Arrange
            String name = "Wireless Mouse";
            Money price = new Money(new BigDecimal("49.99"));

            // Act
            Product product = Product.create(name, price);

            // Assert
            assertThat(product).isNotNull();
            assertThat(product.id()).isNull();
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
        }

        @Test
        @DisplayName("Rule 1.1: should reconstitute existing product with all attributes")
        void should_reconstitute_product() {
            // Arrange
            ProductId productId = new ProductId(10L);
            String name = "Gaming Monitor";
            Money price = new Money(new BigDecimal("299.99"));
            byte[] details = "{\"brand\":\"Dell\"}".getBytes();
            byte[] image = new byte[]{1, 2, 3};

            // Act
            Product product = Product.reconstitute(productId, name, price, details, image);

            // Assert
            assertThat(product.id()).isEqualTo(productId);
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
            assertThat(product.details()).isEqualTo(details);
            assertThat(product.image()).isEqualTo(image);
        }

        @Test
        @DisplayName("Rule 1.2: should throw exception when product name is null or blank")
        void should_throw_exception_when_product_name_is_invalid() {
            ProductId productId = new ProductId(1L);
            Money price = new Money(new BigDecimal("129.99"));

            assertThatThrownBy(() -> Product.create(productId, null, price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot be blank");

            assertThatThrownBy(() -> Product.create(productId, "   ", price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot be blank");

            String longName = "A".repeat(256);
            assertThatThrownBy(() -> Product.create(productId, longName, price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot exceed 255 characters");
        }

        @Test
        @DisplayName("Rule 1.3: should throw exception when unit price is null")
        void should_throw_exception_when_unit_price_is_null() {
            ProductId productId = new ProductId(1L);

            assertThatThrownBy(() -> Product.create(productId, "Valid Name", null))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Unit price cannot be null");
        }
    }
}
