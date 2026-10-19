package com.ecommerce.product.application;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductDetails;
import com.ecommerce.product.domain.ProductImage;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    @Test
    @DisplayName("Should return ProductResponse when product exists")
    void should_get_product_successfully() {
        // Given
        ProductId productId = new ProductId(100L);
        ProductDetails details = ProductDetails.of("{\"brand\": \"Logitech\"}");
        ProductImage image = ProductImage.reconstitute(
                new byte[]{1, 2, 3},
                "image/png",
                "keyboard.png",
                "UTF-8",
                LocalDateTime.now()
        );

        Product product = Product.reconstitute(
                productId,
                "Wireless Mouse",
                new Money(new BigDecimal("49.99")),
                details,
                image
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        GetProductQuery query = new GetProductQuery(productId);

        // When
        ProductResponse response = productService.getProduct(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(productId);
        assertThat(response.name()).isEqualTo("Wireless Mouse");
        assertThat(response.unitPrice()).isEqualTo(new Money(new BigDecimal("49.99")));
        assertThat(response.detailsJson()).isEqualTo("{\"brand\": \"Logitech\"}");
        assertThat(response.hasImage()).isTrue();
        assertThat(response.imageFilename()).isEqualTo("keyboard.png");
        assertThat(response.imageMimeType()).isEqualTo("image/png");
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist")
    void should_throw_exception_when_product_not_found() {
        // Given
        ProductId nonExistentId = new ProductId(999L);
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        GetProductQuery query = new GetProductQuery(nonExistentId);

        // When & Then
        assertThatThrownBy(() -> productService.getProduct(query))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Should change product price successfully and save updated entity")
    void should_change_product_price_successfully() {
        // Given
        ProductId productId = new ProductId(100L);
        Product product = Product.reconstitute(
                productId,
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")),
                null,
                null
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Money newPrice = new Money(new BigDecimal("149.99"));
        ChangeProductPriceCommand command = new ChangeProductPriceCommand(productId, newPrice);

        // When
        productService.changeProductPrice(command);

        // Then
        assertThat(product.unitPrice()).isEqualTo(newPrice);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when changing price of non-existent product")
    void should_throw_exception_when_changing_price_of_non_existent_product() {
        // Given
        ProductId nonExistentId = new ProductId(999L);
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        ChangeProductPriceCommand command = new ChangeProductPriceCommand(
                nonExistentId,
                new Money(new BigDecimal("99.99"))
        );

        // When & Then
        assertThatThrownBy(() -> productService.changeProductPrice(command))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update product details successfully and save updated entity")
    void should_update_product_details_successfully() {
        // Given
        ProductId productId = new ProductId(100L);
        Product product = Product.reconstitute(
                productId,
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")),
                null,
                null
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        String detailsJson = "{\"layout\": \"ANSI\", \"wireless\": true}";
        UpdateProductDetailsCommand command = new UpdateProductDetailsCommand(productId, detailsJson);

        // When
        productService.updateProductDetails(command);

        // Then
        assertThat(product.details()).isNotNull();
        assertThat(product.details().value()).isEqualTo(detailsJson);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should clear product details when details JSON is null or blank")
    void should_clear_product_details_when_json_is_null() {
        // Given
        ProductId productId = new ProductId(100L);
        Product product = Product.reconstitute(
                productId,
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")),
                ProductDetails.of("{\"layout\": \"ANSI\"}"),
                null
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        UpdateProductDetailsCommand command = new UpdateProductDetailsCommand(productId, null);

        // When
        productService.updateProductDetails(command);

        // Then
        assertThat(product.details()).isNull();
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when updating details of non-existent product")
    void should_throw_exception_when_updating_details_of_non_existent_product() {
        // Given
        ProductId nonExistentId = new ProductId(999L);
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        UpdateProductDetailsCommand command = new UpdateProductDetailsCommand(
                nonExistentId,
                "{\"color\": \"black\"}"
        );

        // When & Then
        assertThatThrownBy(() -> productService.updateProductDetails(command))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should attach product image successfully and save updated entity")
    void should_attach_product_image_successfully() {
        // Given
        ProductId productId = new ProductId(100L);
        Product product = Product.reconstitute(
                productId,
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")),
                null,
                null
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        byte[] content = new byte[]{1, 2, 3, 4};
        AttachProductImageCommand command = new AttachProductImageCommand(
                productId,
                content,
                "image/png",
                "keyboard.png",
                "UTF-8"
        );

        // When
        productService.attachProductImage(command);

        // Then
        assertThat(product.image()).isNotNull();
        assertThat(product.image().content()).isEqualTo(content);
        assertThat(product.image().mimeType()).isEqualTo("image/png");
        assertThat(product.image().filename()).isEqualTo("keyboard.png");
        assertThat(product.image().charset()).isEqualTo("UTF-8");
        assertThat(product.image().lastUpdated()).isNotNull();
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when attaching image to non-existent product")
    void should_throw_exception_when_attaching_image_to_non_existent_product() {
        // Given
        ProductId nonExistentId = new ProductId(999L);
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        AttachProductImageCommand command = new AttachProductImageCommand(
                nonExistentId,
                new byte[]{1, 2, 3},
                "image/jpeg",
                "photo.jpg",
                "UTF-8"
        );

        // When & Then
        assertThatThrownBy(() -> productService.attachProductImage(command))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return batch product prices for requested product IDs")
    void should_get_product_prices_in_batch() {
        // Given
        ProductId id1 = new ProductId(101L);
        ProductId id2 = new ProductId(102L);

        Product p1 = Product.reconstitute(id1, "Keyboard",
                new Money(new BigDecimal("129.99")), null, null);
        Product p2 = Product.reconstitute(id2, "Mouse",
                new Money(new BigDecimal("49.99")), null, null);

        when(productRepository.findAllById(List.of(id1, id2))).thenReturn(List.of(p1, p2));

        // When
        Map<ProductId, Money> prices = productService.getProductPrices(List.of(id1, id2));

        // Then
        assertThat(prices).hasSize(2)
                .containsEntry(id1, new Money(new BigDecimal("129.99")))
                .containsEntry(id2, new Money(new BigDecimal("49.99")));
    }

    @Test
    @DisplayName("Should return batch product names for requested product IDs")
    void should_get_product_names_in_batch() {
        // Given
        ProductId id1 = new ProductId(101L);
        ProductId id2 = new ProductId(102L);

        Product p1 = Product.reconstitute(id1, "Mechanical Keyboard",
                new Money(new BigDecimal("129.99")), null, null);
        Product p2 = Product.reconstitute(id2, "Wireless Mouse",
                new Money(new BigDecimal("49.99")), null, null);

        when(productRepository.findAllById(List.of(id1, id2))).thenReturn(List.of(p1, p2));

        // When
        Map<ProductId, String> names = productService.getProductNames(List.of(id1, id2));

        // Then
        assertThat(names).hasSize(2)
                .containsEntry(id1, "Mechanical Keyboard")
                .containsEntry(id2, "Wireless Mouse");
    }

    @Test
    @DisplayName("Should return empty map when requested product IDs list is empty or null")
    void should_return_empty_map_when_product_ids_is_empty_or_null() {
        // When & Then
        assertThat(productService.getProductPrices(List.of())).isEmpty();
        assertThat(productService.getProductPrices(null)).isEmpty();
        assertThat(productService.getProductNames(List.of())).isEmpty();
        assertThat(productService.getProductNames(null)).isEmpty();
    }
}