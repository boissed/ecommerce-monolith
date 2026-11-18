package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CreateStoreCommand;
import com.ecommerce.inventory.application.StoreApplicationService;
import com.ecommerce.inventory.domain.StoreId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreApplicationService storeService;

    @PostMapping
    public ResponseEntity<CreateStoreResponseDto> createStore(
            @Valid @RequestBody CreateStoreRequest request
    ) {
        StoreId storeId = storeService.createStore(new CreateStoreCommand(
                request.storeName(),
                request.webAddress(),
                request.physicalAddress(),
                request.latitude(),
                request.longitude()
        ));

        URI location = URI.create("/api/stores/" + storeId.value());
        return ResponseEntity.created(location)
                .body(new CreateStoreResponseDto(storeId.value()));
    }
}
