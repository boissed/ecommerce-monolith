package com.ecommerce.order.api;

import com.ecommerce.order.application.OrderItemCommand;
import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.application.PlaceOrderCommand;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderIdResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        List<OrderItemCommand> itemCommands = request.items().stream()
                .map(item -> new OrderItemCommand(
                        new ProductId(item.productId()),
                        new Quantity(item.quantity())
                ))
                .toList();

        PlaceOrderCommand command = new PlaceOrderCommand(
                new CustomerId(request.customerId()),
                itemCommands
        );

        OrderId orderId = orderService.placeOrder(command);
        URI location = URI.create("/api/orders/" + orderId.value());

        return ResponseEntity.created(location)
                .body(new OrderIdResponse(orderId.value()));
    }
}
