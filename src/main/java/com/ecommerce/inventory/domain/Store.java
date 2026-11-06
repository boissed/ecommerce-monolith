package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.StoreValidationException;

import java.math.BigDecimal;
import java.util.Objects;

public class Store {

    private static final BigDecimal MIN_LATITUDE = new BigDecimal("-90.0");
    private static final BigDecimal MAX_LATITUDE = new BigDecimal("90.0");
    private static final BigDecimal MIN_LONGITUDE = new BigDecimal("-180.0");
    private static final BigDecimal MAX_LONGITUDE = new BigDecimal("180.0");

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
        validateAddresses(webAddress, physicalAddress);
        validateCoordinates(latitude, longitude);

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
        validateAddresses(webAddress, physicalAddress);
        validateCoordinates(latitude, longitude);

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

    public void attachLogo(StoreLogo logo) {
        if (logo == null) {
            throw new StoreValidationException("Store logo cannot be null");
        }
        this.logo = logo;
    }

    public void removeLogo() {
        this.logo = null;
    }

    private static void validateStoreName(String storeName) {
        if (storeName == null || storeName.isBlank()) {
            throw new StoreValidationException("Store name cannot be blank");
        }
        if (storeName.length() > 255) {
            throw new StoreValidationException("Store name cannot exceed 255 characters");
        }
    }

    private static void validateAddresses(String webAddress, String physicalAddress) {
        boolean hasWebAddress = webAddress != null && !webAddress.isBlank();
        boolean hasPhysicalAddress = physicalAddress != null && !physicalAddress.isBlank();

        if (!hasWebAddress && !hasPhysicalAddress) {
            throw new StoreValidationException("Store must have at least a web address or physical address");
        }
        if (webAddress != null && webAddress.length() > 100) {
            throw new StoreValidationException("Web address cannot exceed 100 characters");
        }
        if (physicalAddress != null && physicalAddress.length() > 512) {
            throw new StoreValidationException("Physical address cannot exceed 512 characters");
        }
    }

    private static void validateCoordinates(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null && longitude == null) {
            return;
        }
        if (latitude == null || longitude == null) {
            throw new StoreValidationException("Both latitude and longitude must be provided together");
        }
        if (latitude.compareTo(MIN_LATITUDE) < 0 || latitude.compareTo(MAX_LATITUDE) > 0) {
            throw new StoreValidationException("Latitude must be between -90.0 and +90.0");
        }
        if (longitude.compareTo(MIN_LONGITUDE) < 0 || longitude.compareTo(MAX_LONGITUDE) > 0) {
            throw new StoreValidationException("Longitude must be between -180.0 and +180.0");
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