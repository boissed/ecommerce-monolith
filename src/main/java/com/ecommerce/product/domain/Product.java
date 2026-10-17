package com.ecommerce.product.domain;

import com.ecommerce.product.domain.exception.ProductValidationException;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;

import java.util.Objects;

public class Product {

    private ProductId id;
    private String name;
    private Money unitPrice;
    private ProductDetails details;
    private byte[] image;

    // Private constructor - use factory / reconstitution methods
    private Product() {
    }

    // Factory methods (creates new Product)
    public static Product create(ProductId id, String name, Money unitPrice) {
        return create(id, name, unitPrice, null);
    }

    public static Product create(String name, Money unitPrice) {
        return create(null, name, unitPrice, null);
    }

    public static Product create(String name, Money unitPrice, ProductDetails details) {
        return create(null, name, unitPrice, details);
    }

    public static Product create(ProductId id, String name, Money unitPrice, ProductDetails details) {
        validateName(name);
        validateUnitPrice(unitPrice);

        Product product = new Product();
        product.id = id;
        product.name = name;
        product.unitPrice = unitPrice;
        product.details = details;
        return product;
    }

    // Reconstitution method for persistence/infrastructure layer
    public static Product reconstitute(ProductId id, String name, Money unitPrice, ProductDetails details, byte[] image) {
        validateName(name);
        validateUnitPrice(unitPrice);

        Product product = new Product();
        product.id = id;
        product.name = name;
        product.unitPrice = unitPrice;
        product.details = details;
        product.image = image;
        return product;
    }

    // Business Logic: Update product price
    public void changePrice(Money newPrice) {
        validateUnitPrice(newPrice);
        this.unitPrice = newPrice;
    }

    // Business Logic: Update product details (JSON)
    public void updateDetails(ProductDetails details) {
        this.details = details;
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ProductValidationException("Product name cannot be blank");
        }
        if (name.length() > 255) {
            throw new ProductValidationException("Product name cannot exceed 255 characters");
        }
    }

    private static void validateUnitPrice(Money unitPrice) {
        if (unitPrice == null) {
            throw new ProductValidationException("Unit price cannot be null");
        }
    }

    // Accessors (record-style, read-only)
    public ProductId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public ProductDetails details() {
        return details;
    }

    public byte[] image() {
        return image;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}