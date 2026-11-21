
package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CheckStockAvailabilityQuery;
import com.ecommerce.inventory.application.GetInventoryByIdQuery;
import com.ecommerce.inventory.application.GetInventoryQuery;
import com.ecommerce.inventory.application.InitializeInventoryCommand;
import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.InventoryResponse;
import com.ecommerce.inventory.application.ReduceStockCommand;
import com.ecommerce.inventory.application.ReplenishStockCommand;
import com.ecommerce.inventory.application.StockOperationResponse;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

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

    @GetMapping("/availability")
    public ResponseEntity<StockAvailabilityResponseDto> checkAvailability(
            @RequestParam Long storeId,
            @RequestParam Long productId,
            @RequestParam int quantity
    ) {
        boolean available = inventoryService.isStockAvailable(new CheckStockAvailabilityQuery(
                new StoreId(storeId),
                new ProductId(productId),
                new Quantity(quantity)
        ));
        return ResponseEntity.ok(new StockAvailabilityResponseDto(storeId, productId, quantity, available));
    }

    @GetMapping(params = {"storeId", "productId"})
    public ResponseEntity<InventoryResponseDto> getInventoryByStoreAndProduct(
            @RequestParam Long storeId,
            @RequestParam Long productId
    ) {
        InventoryResponse response = inventoryService.getInventory(new GetInventoryQuery(
                new StoreId(storeId),
                new ProductId(productId)
        ));
        return ResponseEntity.ok(InventoryResponseDto.from(response));
    }

    @GetMapping(params = "storeId")
    public ResponseEntity<List<InventoryResponseDto>> getInventoryByStore(@RequestParam Long storeId) {
        List<InventoryResponseDto> responses = inventoryService.getInventoryByStore(new StoreId(storeId)).stream()
                .map(InventoryResponseDto::from)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(params = "productId")
    public ResponseEntity<List<InventoryResponseDto>> getInventoryByProduct(@RequestParam Long productId) {
        List<InventoryResponseDto> responses = inventoryService.getInventoryByProduct(new ProductId(productId)).stream()
                .map(InventoryResponseDto::from)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/replenish")
    public ResponseEntity<StockOperationResponseDto> replenishStock(
            @Valid @RequestBody ReplenishStockRequest request
    ) {
        StockOperationResponse response = inventoryService.replenishStock(new ReplenishStockCommand(
                new StoreId(request.storeId()),
                new ProductId(request.productId()),
                new Quantity(request.quantity())
        ));
        return ResponseEntity.ok(StockOperationResponseDto.from(response));
    }

    @PostMapping("/reduce")
    public ResponseEntity<StockOperationResponseDto> reduceStock(
            @Valid @RequestBody ReduceStockRequest request
    ) {
        StockOperationResponse response = inventoryService.reduceStock(new ReduceStockCommand(
                new StoreId(request.storeId()),
                new ProductId(request.productId()),
                new Quantity(request.quantity())
        ));
        return ResponseEntity.ok(StockOperationResponseDto.from(response));
    }
}