package com.ecommerce.order.api;

import com.ecommerce.order.application.*;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetails(
            @PathVariable String orderId,
            @RequestHeader("X-Customer-Id") Long customerId) {

        GetOrderQuery query = new GetOrderQuery(
                new OrderId(orderId),
                new CustomerId(customerId)
        );

        OrderDTO dto = orderService.getOrderDetails(query);

        List<OrderItemResponse> itemResponses = dto.items().stream()
                .map(item -> new OrderItemResponse(
                        item.productId().value(),
                        item.productName(),
                        item.price().amount(),
                        item.quantity().value(),
                        item.subtotal().amount()
                ))
                .toList();

        OrderResponse response = new OrderResponse(
                dto.orderId().value(),
                dto.customerId().value(),
                dto.status().name(),
                dto.totalAmount().amount(),
                itemResponses
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable String orderId,
            @RequestHeader("X-Customer-Id") Long customerId,
            @RequestBody(required = false) CancelOrderRequest request) {

        String reason = (request != null) ? request.reason() : null;

        CancelOrderCommand command = new CancelOrderCommand(
                new OrderId(orderId),
                new CustomerId(customerId),
                reason
        );

        orderService.cancelOrder(command);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<Void> confirmOrder(@PathVariable String orderId) {
        ConfirmOrderCommand command = new ConfirmOrderCommand(new OrderId(orderId));
        orderService.confirmOrder(command);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<OrderSummaryResponse>> listCustomerOrders(
            @RequestParam Long customerId,
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {

        ListCustomerOrdersQuery query = new ListCustomerOrdersQuery(
                new CustomerId(customerId),
                status,
                pageable
        );

        Page<OrderSummaryDTO> summaryDTOPage = orderService.listCustomerOrders(query);

        Page<OrderSummaryResponse> responsePage = summaryDTOPage.map(dto -> new OrderSummaryResponse(
                dto.orderId().value(),
                dto.status().name(),
                dto.totalAmount().amount(),
                dto.itemCount()
        ));

        return ResponseEntity.ok(responsePage);
    }
}
