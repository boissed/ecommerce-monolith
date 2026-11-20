
package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import java.util.List;

public interface StoreApplicationService {
    StoreId createStore(CreateStoreCommand command);
    void updateStoreLogo(UpdateStoreLogoCommand command);
    void removeStoreLogo(RemoveStoreLogoCommand command);
    StoreResponse getStore(GetStoreQuery query);
    StoreLogoResponse getStoreLogo(GetStoreLogoQuery query);
    StoreResponse getStoreByName(String storeName);
    List<StoreResponse> getAllStores();
}