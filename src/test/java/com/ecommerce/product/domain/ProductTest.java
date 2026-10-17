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
        @DisplayName("Rule 1.1: should create new product with mandatory attributes")
        void should_create_product_with_valid_attributes() {
            // Given
            String name = "Wireless Mechanical Keyboard";
            Money price = new Money(new BigDecimal("129.99"));

            // When
            Product product = Product.create(name, price);

            // Then
            assertThat(product).isNotNull();
            assertThat(product.id()).isNull();
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
            assertThat(product.details()).isNull();
            assertThat(product.image()).isNull();
        }

        @Test
        @DisplayName("Rule 1.1: should create product with pre-assigned id")
        void should_create_product_with_pre_assigned_id() {
            // Given
            ProductId productId = new ProductId(1L);
            String name = "Wireless Mouse";
            Money price = new Money(new BigDecimal("49.99"));

            // When
            Product product = Product.create(productId, name, price);

            // Then
            assertThat(product.id()).isEqualTo(productId);
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
        }

        @Test
        @DisplayName("Rule 1.1: should reconstitute existing product with all attributes")
        void should_reconstitute_product() {
            // Given
            ProductId productId = new ProductId(10L);
            String name = "Gaming Monitor";
            Money price = new Money(new BigDecimal("299.99"));
            ProductDetails details = ProductDetails.of("{\"brand\":\"Dell\"}");
            ProductImage image = ProductImage.of(new byte[]{1, 2, 3}, "image/png", "monitor.png", "UTF-8");

            // When
            Product product = Product.reconstitute(productId, name, price, details, image);

            // Then
            assertThat(product.id()).isEqualTo(productId);
            assertThat(product.name()).isEqualTo(name);
            assertThat(product.unitPrice()).isEqualTo(price);
            assertThat(product.details()).isEqualTo(details);
            assertThat(product.image()).isEqualTo(image);
        }

        @Test
        @DisplayName("Rule 1.1: should throw exception when reconstituting with null id")
        void should_throw_exception_when_reconstituting_with_null_id() {
            // Given
            String name = "Gaming Monitor";
            Money price = new Money(new BigDecimal("299.99"));

            // When & Then
            assertThatThrownBy(() -> Product.reconstitute(null, name, price, null, null))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product ID cannot be null when reconstituting");
        }

        @Test
        @DisplayName("Rule 1.2: should throw exception when product name is null or blank")
        void should_throw_exception_when_product_name_is_invalid() {
            Money price = new Money(new BigDecimal("129.99"));

            assertThatThrownBy(() -> Product.create(null, price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot be blank");

            assertThatThrownBy(() -> Product.create("   ", price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot be blank");

            String longName = "A".repeat(256);
            assertThatThrownBy(() -> Product.create(longName, price))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product name cannot exceed 255 characters");
        }

        @Test
        @DisplayName("Rule 1.3: should throw exception when unit price is null")
        void should_throw_exception_when_unit_price_is_null() {
            assertThatThrownBy(() -> Product.create("Valid Name", null))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Unit price cannot be null");
        }
    }

    @Nested
    @DisplayName("Category 2: Price & Details Management")
    class PriceAndDetailsManagementTests {

        @Test
        @DisplayName("Rule 2.1: should successfully update product price")
        void should_update_product_price() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));
            Money newPrice = new Money(new BigDecimal("79.99"));

            // When
            product.changePrice(newPrice);

            // Then
            assertThat(product.unitPrice()).isEqualTo(newPrice);
        }

        @Test
        @DisplayName("Rule 2.1: should throw exception when updating price to null")
        void should_throw_exception_when_updating_price_to_null() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));

            // When & Then
            assertThatThrownBy(() -> product.changePrice(null))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Unit price cannot be null");
        }

        @Test
        @DisplayName("Rule 2.2: should update product details with valid JSON")
        void should_update_product_details() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));
            ProductDetails details = ProductDetails.of("{\"brand\":\"Logitech\",\"wireless\":true}");

            // When
            product.updateDetails(details);

            // Then
            assertThat(product.details()).isEqualTo(details);
            assertThat(product.details().value()).isEqualTo("{\"brand\":\"Logitech\",\"wireless\":true}");
        }

        @Test
        @DisplayName("Rule 2.2: should allow clearing product details by setting to null")
        void should_clear_product_details() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));
            product.updateDetails(ProductDetails.of("{\"brand\":\"Logitech\"}"));

            // When
            product.updateDetails(null);

            // Then
            assertThat(product.details()).isNull();
        }

        @Test
        @DisplayName("Rule 2.2: should throw exception when creating ProductDetails with invalid JSON or blank")
        void should_throw_exception_when_product_details_json_is_invalid() {
            // When & Then
            assertThatThrownBy(() -> ProductDetails.of(null))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product details JSON cannot be blank");

            assertThatThrownBy(() -> ProductDetails.of("   "))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product details JSON cannot be blank");

            assertThatThrownBy(() -> ProductDetails.of("not a json string"))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Product details must be valid JSON");
        }
    }

    @Nested
    @DisplayName("Category 3: Product Image Management")
    class ImageManagementTests {

        @Test
        @DisplayName("Rule 3.1: should attach product image with valid metadata")
        void should_attach_product_image() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));
            byte[] content = new byte[]{10, 20, 30};
            ProductImage image = ProductImage.of(
                    content,
                    "image/png",
                    "keyboard.png",
                    "UTF-8"
            );

            // When
            product.attachImage(image);

            // Then
            assertThat(product.image()).isEqualTo(image);
            assertThat(product.image().content()).isEqualTo(content);
            assertThat(product.image().mimeType()).isEqualTo("image/png");
            assertThat(product.image().filename()).isEqualTo("keyboard.png");
            assertThat(product.image().charset()).isEqualTo("UTF-8");
            assertThat(product.image().lastUpdated()).isNotNull();
        }

        @Test
        @DisplayName("Rule 3.1: should throw exception when creating ProductImage with empty or null content")
        void should_throw_exception_when_image_content_is_invalid() {
            // When & Then
            assertThatThrownBy(() -> ProductImage.of(null, "image/png", "test.png", "UTF-8"))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Image content cannot be empty");

            assertThatThrownBy(() -> ProductImage.of(new byte[]{}, "image/png", "test.png", "UTF-8"))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Image content cannot be empty");
        }

        @Test
        @DisplayName("Rule 3.1: should throw exception when creating ProductImage with blank mimeType or filename")
        void should_throw_exception_when_image_metadata_is_blank() {
            byte[] content = new byte[]{1, 2, 3};

            // When & Then
            assertThatThrownBy(() -> ProductImage.of(content, "", "test.png", "UTF-8"))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Image MIME type cannot be blank");

            assertThatThrownBy(() -> ProductImage.of(content, "image/png", "  ", "UTF-8"))
                    .isInstanceOf(ProductValidationException.class)
                    .hasMessage("Image filename cannot be blank");
        }

        @Test
        @DisplayName("Rule 3.2: should remove product image")
        void should_remove_product_image() {
            // Given
            Product product = Product.create("Wireless Keyboard", new Money(new BigDecimal("99.99")));
            ProductImage image = ProductImage.of(new byte[]{1, 2}, "image/png", "img.png", "UTF-8");
            product.attachImage(image);

            // When
            product.removeImage();

            // Then
            assertThat(product.image()).isNull();
        }
    }
}