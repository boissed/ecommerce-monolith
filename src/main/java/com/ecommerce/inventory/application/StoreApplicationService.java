package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;

public interface StoreApplicationService {
    StoreId createStore(CreateStoreCommand command);
    void updateStoreLogo(UpdateStoreLogoCommand command);
    void removeStoreLogo(RemoveStoreLogoCommand command);
    StoreResponse getStore(GetStoreQuery query);
    StoreResponse getStoreByName(String storeName);
}