package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.infrastructure.persistence.InventoryJpaEntity;
import com.ecommerce.inventory.infrastructure.persistence.SpringDataJpaInventoryRepository;
import com.ecommerce.shared.domain.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InventoryRepositoryImpl implements InventoryRepository {

    private final SpringDataJpaInventoryRepository jpaRepository;

    @Override
    public Inventory save(Inventory inventory) {
        InventoryJpaEntity entity = toJpaEntity(inventory);
        InventoryJpaEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Inventory> findById(InventoryId id) {
        if (id == null || id.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Inventory> findByStoreIdAndProductId(StoreId storeId, ProductId productId) {
        if (storeId == null || storeId.value() == null || productId == null || productId.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findByStoreIdAndProductId(storeId.value(), productId.value()).map(this::toDomain);
    }

    @Override
    public Optional<Inventory> findByStoreIdAndProductIdForUpdate(StoreId storeId, ProductId productId) {
        if (storeId == null || storeId.value() == null || productId == null || productId.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findByStoreIdAndProductIdForUpdate(storeId.value(), productId.value()).map(this::toDomain);
    }

    @Override
    public List<Inventory> findByStoreId(StoreId storeId) {
        if (storeId == null || storeId.value() == null) {
            return List.of();
        }
        return jpaRepository.findByStoreId(storeId.value()).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Inventory> findByProductId(ProductId productId) {
        if (productId == null || productId.value() == null) {
            return List.of();
        }
        return jpaRepository.findByProductId(productId.value()).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByStoreIdAndProductId(StoreId storeId, ProductId productId) {
        if (storeId == null || storeId.value() == null || productId == null || productId.value() == null) {
            return false;
        }
        return jpaRepository.existsByStoreIdAndProductId(storeId.value(), productId.value());
    }

    private InventoryJpaEntity toJpaEntity(Inventory inventory) {
        InventoryJpaEntity entity = new InventoryJpaEntity();
        if (inventory.id() != null) {
            entity.setId(inventory.id().value());
        }
        entity.setStoreId(inventory.storeId().value());
        entity.setProductId(inventory.productId().value());
        entity.setProductInventory(inventory.productInventory());
        return entity;
    }

    private Inventory toDomain(InventoryJpaEntity entity) {
        return Inventory.reconstitute(
                new InventoryId(entity.getId()),
                new StoreId(entity.getStoreId()),
                new ProductId(entity.getProductId()),
                entity.getProductInventory()
        );
    }
}