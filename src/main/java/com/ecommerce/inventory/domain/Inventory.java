package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.InsufficientStockException;
import com.ecommerce.inventory.domain.exception.InventoryValidationException;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

import java.util.Objects;

public class Inventory {

    private InventoryId id;
    private StoreId storeId;
    private ProductId productId;
    private int productInventory;

    private Inventory() {
    }

    public static Inventory create(StoreId storeId, ProductId productId, int productInventory) {
        return create(null, storeId, productId, productInventory);
    }

    public static Inventory create(InventoryId id, StoreId storeId, ProductId productId, int productInventory) {
        validateStoreId(storeId);
        validateProductId(productId);
        validateProductInventory(productInventory);

        Inventory inventory = new Inventory();
        inventory.id = id;
        inventory.storeId = storeId;
        inventory.productId = productId;
        inventory.productInventory = productInventory;
        return inventory;
    }

    public static Inventory reconstitute(InventoryId id, StoreId storeId, ProductId productId, int productInventory) {
        if (id == null) {
            throw new InventoryValidationException("Inventory ID cannot be null when reconstituting");
        }
        validateStoreId(storeId);
        validateProductId(productId);
        validateProductInventory(productInventory);

        Inventory inventory = new Inventory();
        inventory.id = id;
        inventory.storeId = storeId;
        inventory.productId = productId;
        inventory.productInventory = productInventory;
        return inventory;
    }

    public void replenishStock(Quantity quantity) {
        if (quantity == null) {
            throw new InventoryValidationException("Replenish quantity cannot be null");
        }
        this.productInventory += quantity.value();
    }

    public void reduceStock(Quantity quantity) {
        if (quantity == null) {
            throw new InventoryValidationException("Reduce quantity cannot be null");
        }
        if (quantity.value() > this.productInventory) {
            throw new InsufficientStockException(
                    String.format("Insufficient stock: available %d, requested %d", this.productInventory, quantity.value())
            );
        }
        this.productInventory -= quantity.value();
    }

    public boolean isAvailable(Quantity quantity) {
        if (quantity == null) {
            throw new InventoryValidationException("Requested quantity cannot be null");
        }
        return this.productInventory >= quantity.value();
    }

    private static void validateStoreId(StoreId storeId) {
        if (storeId == null) {
            throw new InventoryValidationException("Store ID cannot be null");
        }
    }

    private static void validateProductId(ProductId productId) {
        if (productId == null) {
            throw new InventoryValidationException("Product ID cannot be null");
        }
    }

    private static void validateProductInventory(int productInventory) {
        if (productInventory < 0) {
            throw new InventoryValidationException("Product inventory cannot be negative");
        }
    }

    public InventoryId id() {
        return id;
    }

    public StoreId storeId() {
        return storeId;
    }

    public ProductId productId() {
        return productId;
    }

    public int productInventory() {
        return productInventory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Inventory inventory = (Inventory) o;
        return Objects.equals(id, inventory.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}