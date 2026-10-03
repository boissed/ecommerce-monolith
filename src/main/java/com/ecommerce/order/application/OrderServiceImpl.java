package com.ecommerce.order.application;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderRepository;
import com.ecommerce.product.application.ProductService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;

import java.util.List;
import java.util.Map;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderServiceImpl(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    @Override
    public OrderId placeOrder(PlaceOrderCommand command) {
        List<ProductId> productIds = command.items().stream()
                .map(OrderItemCommand::productId)
                .toList();

        Map<ProductId, Money> prices = productService.getProductPrices(productIds);

        List<OrderItem> orderItems = command.items().stream()
                .map(item -> {
                    Money price = prices.get(item.productId());
                    if (price == null) {
                        throw new ProductNotFoundException(item.productId());
                    }
                    return new OrderItem(item.productId(), price, item.quantity());
                })
                .toList();

        Order order = Order.create(command.customerId(), orderItems);
        Order savedOrder = orderRepository.save(order);

        return savedOrder.id();
    }
}

