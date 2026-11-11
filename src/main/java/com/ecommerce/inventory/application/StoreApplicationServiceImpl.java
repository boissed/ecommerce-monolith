package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}