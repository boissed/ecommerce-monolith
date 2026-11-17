package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.infrastructure.ProductRepositoryImpl;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({StoreRepositoryImpl.class, ProductRepositoryImpl.class, InventoryRepositoryImpl.class})
class InventoryRepositoryIntegrationTest {

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    @DisplayName("should save inventory successfully and assign generated id")
    void should_save_inventory_successfully() {
        Store store = storeRepository.save(Store.create(
                "Warehouse Hub",
                "https://warehouse.example.com",
                "100 Logistics Blvd",
                new BigDecimal("40.000000"),
                new BigDecimal("-74.000000")
        ));

        Product product = productRepository.save(Product.create(
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99"))
        ));

        Inventory inventory = Inventory.create(store.id(), product.id(), 50);

        Inventory savedInventory = inventoryRepository.save(inventory);

        assertThat(savedInventory).isNotNull();
        assertThat(savedInventory.id()).isNotNull();
        assertThat(savedInventory.id().value()).isPositive();
        assertThat(savedInventory.storeId()).isEqualTo(store.id());
        assertThat(savedInventory.productId()).isEqualTo(product.id());
        assertThat(savedInventory.productInventory()).isEqualTo(50);
    }

    @Test
    @DisplayName("should find inventory by id successfully")
    void should_find_inventory_by_id() {
        Store store = storeRepository.save(Store.create(
                "Central Store",
                "https://central.example.com",
                "200 Central Ave",
                new BigDecimal("40.500000"),
                new BigDecimal("-74.200000")
        ));

        Product product = productRepository.save(Product.create(
                "Wireless Mouse",
                new Money(new BigDecimal("49.99"))
        ));

        Inventory savedInventory = inventoryRepository.save(Inventory.create(store.id(), product.id(), 75));

        Optional<Inventory> foundInventory = inventoryRepository.findById(savedInventory.id());

        assertThat(foundInventory).isPresent();
        assertThat(foundInventory.get().id()).isEqualTo(savedInventory.id());
        assertThat(foundInventory.get().storeId()).isEqualTo(store.id());
        assertThat(foundInventory.get().productId()).isEqualTo(product.id());
        assertThat(foundInventory.get().productInventory()).isEqualTo(75);
    }

    @Test
    @DisplayName("should return empty when inventory id is null")
    void should_return_empty_when_inventory_id_is_null() {
        Optional<Inventory> result = inventoryRepository.findById(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return empty when inventory does not exist")
    void should_return_empty_when_inventory_does_not_exist() {
        Optional<Inventory> result = inventoryRepository.findById(new InventoryId(999_999L));

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should find inventory by store id and product id successfully")
    void should_find_inventory_by_store_id_and_product_id() {
        Store store = storeRepository.save(Store.create(
                "East Distribution",
                "https://east.example.com",
                "300 East Blvd",
                new BigDecimal("40.600000"),
                new BigDecimal("-73.900000")
        ));

        Product product = productRepository.save(Product.create(
                "Gaming Headset",
                new Money(new BigDecimal("89.99"))
        ));

        inventoryRepository.save(Inventory.create(store.id(), product.id(), 120));

        Optional<Inventory> foundInventory = inventoryRepository.findByStoreIdAndProductId(store.id(), product.id());

        assertThat(foundInventory).isPresent();
        assertThat(foundInventory.get().storeId()).isEqualTo(store.id());
        assertThat(foundInventory.get().productId()).isEqualTo(product.id());
        assertThat(foundInventory.get().productInventory()).isEqualTo(120);
    }

    @Test
    @DisplayName("should return empty when store id or product id is null")
    void should_return_empty_when_store_id_or_product_id_is_null() {
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(2L);

        assertThat(inventoryRepository.findByStoreIdAndProductId(null, productId)).isEmpty();
        assertThat(inventoryRepository.findByStoreIdAndProductId(storeId, null)).isEmpty();
        assertThat(inventoryRepository.findByStoreIdAndProductId(null, null)).isEmpty();
    }

    @Test
    @DisplayName("should return empty when store and product combination not found")
    void should_return_empty_when_store_and_product_combination_not_found() {
        Optional<Inventory> result = inventoryRepository.findByStoreIdAndProductId(
                new StoreId(999_999L),
                new ProductId(999_999L)
        );

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should find inventory by store and product for update with pessimistic lock successfully")
    void should_find_inventory_by_store_and_product_for_update_with_pessimistic_lock() {
        Store store = storeRepository.save(Store.create(
                "Lock Test Store",
                "https://locktest.example.com",
                "400 Lock Ave",
                new BigDecimal("40.650000"),
                new BigDecimal("-73.950000")
        ));

        Product product = productRepository.save(Product.create(
                "Locked Product",
                new Money(new BigDecimal("199.99"))
        ));

        inventoryRepository.save(Inventory.create(store.id(), product.id(), 200));

        Optional<Inventory> lockedInventory = inventoryRepository.findByStoreIdAndProductIdForUpdate(store.id(), product.id());

        assertThat(lockedInventory).isPresent();
        assertThat(lockedInventory.get().storeId()).isEqualTo(store.id());
        assertThat(lockedInventory.get().productId()).isEqualTo(product.id());
        assertThat(lockedInventory.get().productInventory()).isEqualTo(200);
    }

    @Test
    @DisplayName("should return empty when store id or product id is null for update query")
    void should_return_empty_when_store_id_or_product_id_is_null_for_update() {
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(2L);

        assertThat(inventoryRepository.findByStoreIdAndProductIdForUpdate(null, productId)).isEmpty();
        assertThat(inventoryRepository.findByStoreIdAndProductIdForUpdate(storeId, null)).isEmpty();
        assertThat(inventoryRepository.findByStoreIdAndProductIdForUpdate(null, null)).isEmpty();
    }

    @Test
    @DisplayName("should find all inventory records by store id successfully")
    void should_find_inventory_by_store_id() {
        Store store1 = storeRepository.save(Store.create(
                "Store Alpha",
                "https://alpha.example.com",
                "10 Alpha Way",
                new BigDecimal("40.100000"),
                new BigDecimal("-74.100000")
        ));
        Store store2 = storeRepository.save(Store.create(
                "Store Beta",
                "https://beta.example.com",
                "20 Beta Way",
                new BigDecimal("40.200000"),
                new BigDecimal("-74.200000")
        ));

        Product p1 = productRepository.save(Product.create("Item 1", new Money(new BigDecimal("10.00"))));
        Product p2 = productRepository.save(Product.create("Item 2", new Money(new BigDecimal("20.00"))));
        Product p3 = productRepository.save(Product.create("Item 3", new Money(new BigDecimal("30.00"))));

        inventoryRepository.save(Inventory.create(store1.id(), p1.id(), 10));
        inventoryRepository.save(Inventory.create(store1.id(), p2.id(), 20));
        inventoryRepository.save(Inventory.create(store2.id(), p3.id(), 30));

        List<Inventory> store1Inventory = inventoryRepository.findByStoreId(store1.id());

        assertThat(store1Inventory).hasSize(2);
        assertThat(store1Inventory).extracting(Inventory::productId)
                .containsExactlyInAnyOrder(p1.id(), p2.id());
    }

    @Test
    @DisplayName("should return empty list when store id is null")
    void should_return_empty_list_when_store_id_is_null() {
        List<Inventory> result = inventoryRepository.findByStoreId(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should find all inventory records by product id successfully")
    void should_find_inventory_by_product_id() {
        Store store1 = storeRepository.save(Store.create(
                "Store Gamma",
                "https://gamma.example.com",
                "30 Gamma Way",
                new BigDecimal("40.300000"),
                new BigDecimal("-74.300000")
        ));
        Store store2 = storeRepository.save(Store.create(
                "Store Delta",
                "https://delta.example.com",
                "40 Delta Way",
                new BigDecimal("40.400000"),
                new BigDecimal("-74.400000")
        ));

        Product sharedProduct = productRepository.save(Product.create(
                "Universal Cable",
                new Money(new BigDecimal("15.00"))
        ));

        inventoryRepository.save(Inventory.create(store1.id(), sharedProduct.id(), 15));
        inventoryRepository.save(Inventory.create(store2.id(), sharedProduct.id(), 25));

        List<Inventory> productInventories = inventoryRepository.findByProductId(sharedProduct.id());

        assertThat(productInventories).hasSize(2);
        assertThat(productInventories).extracting(Inventory::storeId)
                .containsExactlyInAnyOrder(store1.id(), store2.id());
    }

    @Test
    @DisplayName("should return empty list when product id is null")
    void should_return_empty_list_when_product_id_is_null() {
        List<Inventory> result = inventoryRepository.findByProductId(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should check inventory exists by store id and product id correctly")
    void should_check_inventory_exists_by_store_id_and_product_id() {
        Store store = storeRepository.save(Store.create(
                "Existence Store",
                "https://exist.example.com",
                "50 Exist Way",
                new BigDecimal("40.500000"),
                new BigDecimal("-74.500000")
        ));

        Product product = productRepository.save(Product.create(
                "Monitor",
                new Money(new BigDecimal("299.99"))
        ));

        inventoryRepository.save(Inventory.create(store.id(), product.id(), 100));

        assertThat(inventoryRepository.existsByStoreIdAndProductId(store.id(), product.id())).isTrue();
        assertThat(inventoryRepository.existsByStoreIdAndProductId(store.id(), new ProductId(999_999L))).isFalse();
        assertThat(inventoryRepository.existsByStoreIdAndProductId(new StoreId(999_999L), product.id())).isFalse();
    }

    @Test
    @DisplayName("should return false when checking inventory existence with null ids")
    void should_return_false_when_checking_inventory_existence_with_null_ids() {
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(2L);

        assertThat(inventoryRepository.existsByStoreIdAndProductId(null, productId)).isFalse();
        assertThat(inventoryRepository.existsByStoreIdAndProductId(storeId, null)).isFalse();
        assertThat(inventoryRepository.existsByStoreIdAndProductId(null, null)).isFalse();
    }
}