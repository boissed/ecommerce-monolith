package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.InsufficientStockException;
import com.ecommerce.inventory.domain.exception.InventoryValidationException;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Inventory Aggregate - Domain Unit Tests")
class InventoryTest {

    @Test
    @DisplayName("Should create inventory with valid attributes without ID")
    void should_create_inventory_with_valid_attributes() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        int initialStock = 50;

        // When
        Inventory inventory = Inventory.create(storeId, productId, initialStock);

        // Then
        assertThat(inventory).isNotNull();
        assertThat(inventory.id()).isNull();
        assertThat(inventory.storeId()).isEqualTo(storeId);
        assertThat(inventory.productId()).isEqualTo(productId);
        assertThat(inventory.productInventory()).isEqualTo(initialStock);
    }

    @Test
    @DisplayName("Should create inventory with pre-assigned ID")
    void should_create_inventory_with_pre_assigned_id() {
        // Given
        InventoryId inventoryId = new InventoryId(10L);
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        int initialStock = 25;

        // When
        Inventory inventory = Inventory.create(inventoryId, storeId, productId, initialStock);

        // Then
        assertThat(inventory.id()).isEqualTo(inventoryId);
        assertThat(inventory.storeId()).isEqualTo(storeId);
        assertThat(inventory.productId()).isEqualTo(productId);
        assertThat(inventory.productInventory()).isEqualTo(initialStock);
    }

    @Test
    @DisplayName("Should reconstitute inventory successfully")
    void should_reconstitute_inventory() {
        // Given
        InventoryId inventoryId = new InventoryId(10L);
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        int stock = 100;

        // When
        Inventory inventory = Inventory.reconstitute(inventoryId, storeId, productId, stock);

        // Then
        assertThat(inventory.id()).isEqualTo(inventoryId);
        assertThat(inventory.storeId()).isEqualTo(storeId);
        assertThat(inventory.productId()).isEqualTo(productId);
        assertThat(inventory.productInventory()).isEqualTo(stock);
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when reconstituting with null ID")
    void should_throw_exception_when_reconstituting_with_null_id() {
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);

        assertThatThrownBy(() -> Inventory.reconstitute(null, storeId, productId, 10))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Inventory ID cannot be null when reconstituting");
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when StoreId is null")
    void should_throw_exception_when_store_id_is_null() {
        ProductId productId = new ProductId(100L);

        assertThatThrownBy(() -> Inventory.create(null, productId, 10))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Store ID cannot be null");
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when ProductId is null")
    void should_throw_exception_when_product_id_is_null() {
        StoreId storeId = new StoreId(1L);

        assertThatThrownBy(() -> Inventory.create(storeId, null, 10))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Product ID cannot be null");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10, -100})
    @DisplayName("Should throw InventoryValidationException when initial stock is negative")
    void should_throw_exception_when_initial_stock_is_negative(int negativeStock) {
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);

        assertThatThrownBy(() -> Inventory.create(storeId, productId, negativeStock))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Product inventory cannot be negative");
    }

    @Test
    @DisplayName("Should replenish stock successfully")
    void should_replenish_stock_successfully() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                50
        );
        Quantity addition = new Quantity(20);

        // When
        inventory.replenishStock(addition);

        // Then
        assertThat(inventory.productInventory()).isEqualTo(70);
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when replenishing with null quantity")
    void should_throw_exception_when_replenishing_with_null_quantity() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                50
        );

        // When & Then
        assertThatThrownBy(() -> inventory.replenishStock(null))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Replenish quantity cannot be null");
    }

    @Test
    @DisplayName("Should reduce stock successfully")
    void should_reduce_stock_successfully() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                50
        );
        Quantity reduction = new Quantity(20);

        // When
        inventory.reduceStock(reduction);

        // Then
        assertThat(inventory.productInventory()).isEqualTo(30);
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when reducing more than available stock")
    void should_throw_insufficient_stock_exception_when_reducing_more_than_available() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                10
        );
        Quantity reduction = new Quantity(15);

        // When & Then
        assertThatThrownBy(() -> inventory.reduceStock(reduction))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Insufficient stock: available 10, requested 15");
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when reducing with null quantity")
    void should_throw_exception_when_reducing_with_null_quantity() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                50
        );

        // When & Then
        assertThatThrownBy(() -> inventory.reduceStock(null))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Reduce quantity cannot be null");
    }

    @Test
    @DisplayName("Should check stock availability correctly")
    void should_check_stock_availability_correctly() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                20
        );

        // When & Then
        assertThat(inventory.isAvailable(new Quantity(10))).isTrue();
        assertThat(inventory.isAvailable(new Quantity(20))).isTrue();
        assertThat(inventory.isAvailable(new Quantity(21))).isFalse();
    }

    @Test
    @DisplayName("Should throw InventoryValidationException when checking availability with null quantity")
    void should_throw_exception_when_checking_availability_with_null_quantity() {
        // Given
        Inventory inventory = Inventory.create(
                new StoreId(1L),
                new ProductId(100L),
                20
        );

        // When & Then
        assertThatThrownBy(() -> inventory.isAvailable(null))
                .isInstanceOf(InventoryValidationException.class)
                .hasMessage("Requested quantity cannot be null");
    }

    @Test
    @DisplayName("Should verify inventory equality based on InventoryId")
    void should_verify_inventory_equality() {
        // Given
        InventoryId id1 = new InventoryId(10L);
        InventoryId id2 = new InventoryId(20L);
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);

        Inventory inv1 = Inventory.create(id1, storeId, productId, 50);
        Inventory inv1SameId = Inventory.create(id1, storeId, productId, 100);
        Inventory inv2 = Inventory.create(id2, storeId, productId, 50);

        // Then
        assertThat(inv1).isEqualTo(inv1SameId);
        assertThat(inv1.hashCode()).isEqualTo(inv1SameId.hashCode());
        assertThat(inv1).isNotEqualTo(inv2);
        assertThat(inv1).isNotEqualTo(null);
        assertThat(inv1).isNotEqualTo(new Object());
    }
}