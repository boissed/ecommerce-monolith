package com.ecommerce.shipping.api;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.application.CreateShipmentCommand;
import com.ecommerce.shipping.application.DeliverShipmentCommand;
import com.ecommerce.shipping.application.GetShipmentQuery;
import com.ecommerce.shipping.application.ShipPackageCommand;
import com.ecommerce.shipping.application.ShipmentApplicationService;
import com.ecommerce.shipping.application.ShipmentResponse;
import com.ecommerce.shipping.application.TrackShipmentInTransitCommand;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentApplicationService shipmentApplicationService;

    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        CreateShipmentCommand command = new CreateShipmentCommand(
                new StoreId(request.storeId()),
                new CustomerId(request.customerId()),
                request.deliveryAddress()
        );
        ShipmentResponse response = shipmentApplicationService.createShipment(command);
        URI location = URI.create("/api/shipments/" + response.shipmentId().value());
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}/ship")
    public ResponseEntity<ShipmentResponse> shipPackage(@PathVariable Long id) {
        ShipmentResponse response = shipmentApplicationService.shipPackage(new ShipPackageCommand(new ShipmentId(id)));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/in-transit")
    public ResponseEntity<ShipmentResponse> trackShipmentInTransit(@PathVariable Long id) {
        ShipmentResponse response = shipmentApplicationService.trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(id)));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/deliver")
    public ResponseEntity<ShipmentResponse> deliverShipment(@PathVariable Long id) {
        ShipmentResponse response = shipmentApplicationService.deliverShipment(new DeliverShipmentCommand(new ShipmentId(id)));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShipmentResponse> getShipmentById(@PathVariable Long id) {
        ShipmentResponse response = shipmentApplicationService.getShipmentById(new GetShipmentQuery(new ShipmentId(id)));
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getShipments(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) ShipmentStatus status
    ) {
        if (storeId != null) {
            return ResponseEntity.ok(shipmentApplicationService.getShipmentsByStore(new StoreId(storeId)));
        }
        if (customerId != null) {
            return ResponseEntity.ok(shipmentApplicationService.getShipmentsByCustomer(new CustomerId(customerId)));
        }
        if (status != null) {
            return ResponseEntity.ok(shipmentApplicationService.getShipmentsByStatus(status));
        }
        return ResponseEntity.ok(List.of());
    }
}