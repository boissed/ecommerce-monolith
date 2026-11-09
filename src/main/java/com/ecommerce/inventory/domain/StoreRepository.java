package com.ecommerce.inventory.domain;

import java.util.List;
import java.util.Optional;

public interface StoreRepository {
    Store save(Store store);
    Optional<Store> findById(StoreId id);
    Optional<Store> findByName(String storeName);
    List<Store> findAll();
    boolean existsByName(String storeName);
}
