package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreLogo;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.inventory.infrastructure.persistence.SpringDataJpaStoreRepository;
import com.ecommerce.inventory.infrastructure.persistence.StoreJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StoreRepositoryImpl implements StoreRepository {

    private final SpringDataJpaStoreRepository jpaRepository;

    @Override
    public Store save(Store store) {
        StoreJpaEntity entity = toJpaEntity(store);
        StoreJpaEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Store> findById(StoreId id) {
        if (id == null || id.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Store> findByName(String storeName) {
        if (storeName == null) {
            return Optional.empty();
        }
        return jpaRepository.findByStoreName(storeName).map(this::toDomain);
    }

    @Override
    public List<Store> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String storeName) {
        if (storeName == null) {
            return false;
        }
        return jpaRepository.existsByStoreName(storeName);
    }

    private StoreJpaEntity toJpaEntity(Store store) {
        StoreJpaEntity entity = new StoreJpaEntity();
        if (store.id() != null) {
            entity.setId(store.id().value());
        }
        entity.setStoreName(store.storeName());
        entity.setWebAddress(store.webAddress());
        entity.setPhysicalAddress(store.physicalAddress());
        entity.setLatitude(store.latitude());
        entity.setLongitude(store.longitude());

        if (store.logo() != null) {
            StoreLogo logo = store.logo();
            entity.setLogo(logo.content());
            entity.setLogoMimeType(logo.mimeType());
            entity.setLogoFilename(logo.filename());
            entity.setLogoCharset(logo.charset());
            entity.setLogoLastUpdated(logo.lastUpdated());
        } else {
            entity.setLogo(null);
            entity.setLogoMimeType(null);
            entity.setLogoFilename(null);
            entity.setLogoCharset(null);
            entity.setLogoLastUpdated(null);
        }
        return entity;
    }

    private Store toDomain(StoreJpaEntity entity) {
        StoreLogo logo = null;
        if (entity.getLogo() != null) {
            logo = new StoreLogo(
                    entity.getLogo(),
                    entity.getLogoMimeType(),
                    entity.getLogoFilename(),
                    entity.getLogoCharset(),
                    entity.getLogoLastUpdated()
            );
        }

        return Store.reconstitute(
                new StoreId(entity.getId()),
                entity.getStoreName(),
                entity.getWebAddress(),
                entity.getPhysicalAddress(),
                entity.getLatitude(),
                entity.getLongitude(),
                logo
        );
    }
}