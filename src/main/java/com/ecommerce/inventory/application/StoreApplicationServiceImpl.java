package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreLogo;
import com.ecommerce.inventory.domain.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StoreApplicationServiceImpl implements StoreApplicationService {

    private final StoreRepository storeRepository;

    @Override
    public StoreId createStore(CreateStoreCommand command) {
        if (storeRepository.existsByName(command.storeName())) {
            throw new StoreAlreadyExistsException(
                    String.format("Store with name '%s' already exists", command.storeName())
            );
        }
        Store store = Store.create(
                command.storeName(),
                command.webAddress(),
                command.physicalAddress(),
                command.latitude(),
                command.longitude()
        );
        Store savedStore = storeRepository.save(store);
        return savedStore.id();
    }

    @Override
    public void updateStoreLogo(UpdateStoreLogoCommand command) {
        Store store = storeRepository.findById(command.storeId())
                .orElseThrow(() -> new StoreNotFoundException(command.storeId()));
        StoreLogo logo = new StoreLogo(
                command.content(),
                command.mimeType(),
                command.filename(),
                command.charset(),
                LocalDate.now()
        );
        store.attachLogo(logo);
        storeRepository.save(store);
    }

    @Override
    public void removeStoreLogo(RemoveStoreLogoCommand command) {
        Store store = storeRepository.findById(command.storeId())
                .orElseThrow(() -> new StoreNotFoundException(command.storeId()));
        store.removeLogo();
        storeRepository.save(store);
    }

    @Override
    @Transactional(readOnly = true)
    public StoreResponse getStore(GetStoreQuery query) {
        Store store = storeRepository.findById(query.storeId())
                .orElseThrow(() -> new StoreNotFoundException(query.storeId()));
        return StoreResponse.from(store);
    }

    @Override
    @Transactional(readOnly = true)
    public StoreLogoResponse getStoreLogo(GetStoreLogoQuery query) {
        Store store = storeRepository.findById(query.storeId())
                .orElseThrow(() -> new StoreNotFoundException(query.storeId()));
        if (store.logo() == null) {
            throw new StoreLogoNotFoundException(query.storeId());
        }
        return StoreLogoResponse.from(store.logo());
    }

    @Override
    @Transactional(readOnly = true)
    public StoreResponse getStoreByName(String storeName) {
        Store store = storeRepository.findByName(storeName)
                .orElseThrow(() -> new StoreNotFoundException(String.format("Store not found with name: %s", storeName)));
        return StoreResponse.from(store);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoreResponse> getAllStores() {
        return storeRepository.findAll().stream()
                .map(StoreResponse::from)
                .toList();
    }
}