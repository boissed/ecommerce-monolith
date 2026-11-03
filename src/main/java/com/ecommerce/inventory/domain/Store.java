package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.StoreValidationException;

import java.math.BigDecimal;
import java.util.Objects;

public class Store {

    private StoreId id;
    private String storeName;
    private String webAddress;
    private String physicalAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private StoreLogo logo;

    private Store() {
    }

    public static Store create(
            String storeName,
            String webAddress,
            String physicalAddress,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        return create(null, storeName, webAddress, physicalAddress, latitude, longitude);
    }

    public static Store create(
            StoreId id,
            String storeName,
            String webAddress,
            String physicalAddress,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        validateStoreName(storeName);

        Store store = new Store();
        store.id = id;
        store.storeName = storeName;
        store.webAddress = webAddress;
        store.physicalAddress = physicalAddress;
        store.latitude = latitude;
        store.longitude = longitude;
        return store;
    }

    public static Store reconstitute(
            StoreId id,
            String storeName,
            String webAddress,
            String physicalAddress,
            BigDecimal latitude,
            BigDecimal longitude,
            StoreLogo logo
    ) {
        if (id == null) {
            throw new StoreValidationException("Store ID cannot be null when reconstituting");
        }
        validateStoreName(storeName);

        Store store = new Store();
        store.id = id;
        store.storeName = storeName;
        store.webAddress = webAddress;
        store.physicalAddress = physicalAddress;
        store.latitude = latitude;
        store.longitude = longitude;
        store.logo = logo;
        return store;
    }

    private static void validateStoreName(String storeName) {
        if (storeName == null || storeName.isBlank()) {
            throw new StoreValidationException("Store name cannot be blank");
        }
        if (storeName.length() > 255) {
            throw new StoreValidationException("Store name cannot exceed 255 characters");
        }
    }

    public StoreId id() {
        return id;
    }

    public String storeName() {
        return storeName;
    }

    public String webAddress() {
        return webAddress;
    }

    public String physicalAddress() {
        return physicalAddress;
    }

    public BigDecimal latitude() {
        return latitude;
    }

    public BigDecimal longitude() {
        return longitude;
    }

    public StoreLogo logo() {
        return logo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Store store = (Store) o;
        return Objects.equals(id, store.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}