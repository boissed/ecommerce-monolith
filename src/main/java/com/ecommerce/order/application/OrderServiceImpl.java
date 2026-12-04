package com.ecommerce.order.application;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderRepository;
import com.ecommerce.order.domain.exception.OrderAccessDeniedException;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.product.application.ProductService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductService productService,
                            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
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

    @Override
    @Transactional
    public void confirmOrder(ConfirmOrderCommand command) {
        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException(command.orderId()));

        order.confirm();
        orderRepository.save(order);

        order.domainEvents().forEach(eventPublisher::publishEvent);
        order.clearDomainEvents();
    }

    @Override
    @Transactional
    public void cancelOrder(CancelOrderCommand command) {
        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException(command.orderId()));

        if (!order.customerId().equals(command.requestingCustomerId())) {
            throw new OrderAccessDeniedException(command.requestingCustomerId(), command.orderId());
        }

        order.cancel();
        orderRepository.save(order);

        order.domainEvents().forEach(eventPublisher::publishEvent);
        order.clearDomainEvents();
    }

    @Override
    public OrderDTO getOrderDetails(GetOrderQuery query) {
        Order order = orderRepository.findById(query.orderId())
                .orElseThrow(() -> new OrderNotFoundException(query.orderId()));

        if (query.requestingCustomerId() != null && !order.customerId().equals(query.requestingCustomerId())) {
            throw new OrderAccessDeniedException(query.requestingCustomerId(), query.orderId());
        }

        List<ProductId> productIds = order.items().stream()
                .map(OrderItem::productId)
                .toList();

        Map<ProductId, String> productNames = productService.getProductNames(productIds);

        List<OrderItemDTO> itemDTOs = order.items().stream()
                .map(item -> new OrderItemDTO(
                        item.productId(),
                        productNames.getOrDefault(item.productId(), "Unknown Product"),
                        item.price(),
                        item.quantity(),
                        item.subtotal()
                ))
                .toList();

        return new OrderDTO(
                order.id(),
                order.customerId(),
                order.status(),
                order.totalAmount(),
                itemDTOs
        );
    }

    @Override
    public Page<OrderSummaryDTO> listCustomerOrders(ListCustomerOrdersQuery query) {
        Page<Order> ordersPage;

        if (query.statusFilter() != null) {
            ordersPage = orderRepository.findByCustomerIdAndStatus(
                    query.customerId(),
                    query.statusFilter(),
                    query.pageable()
            );
        } else {
            ordersPage = orderRepository.findByCustomerId(
                    query.customerId(),
                    query.pageable()
            );
        }

        return ordersPage.map(order -> new OrderSummaryDTO(
                order.id(),
                order.status(),
                order.totalAmount(),
                order.items().size()
        ));
    }
}