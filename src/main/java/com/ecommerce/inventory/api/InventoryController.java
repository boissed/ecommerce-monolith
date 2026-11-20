package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.GetInventoryByIdQuery;
import com.ecommerce.inventory.application.InitializeInventoryCommand;
import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.InventoryResponse;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryApplicationService inventoryService;

    @PostMapping
    public ResponseEntity<InitializeInventoryResponseDto> initializeInventory(
            @Valid @RequestBody InitializeInventoryRequest request
    ) {
        InventoryId inventoryId = inventoryService.initializeInventory(new InitializeInventoryCommand(
                new StoreId(request.storeId()),
                new ProductId(request.productId()),
                request.initialStock()
        ));

        URI location = URI.create("/api/inventory/" + inventoryId.value());
        return ResponseEntity.created(location)
                .body(new InitializeInventoryResponseDto(inventoryId.value()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponseDto> getInventoryById(@PathVariable Long id) {
        InventoryResponse response = inventoryService.getInventoryById(new GetInventoryByIdQuery(new InventoryId(id)));
        return ResponseEntity.ok(InventoryResponseDto.from(response));
    }
}