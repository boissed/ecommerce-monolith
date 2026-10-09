package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderId placeOrder(PlaceOrderCommand command);
    void confirmOrder(ConfirmOrderCommand command);
    void cancelOrder(CancelOrderCommand command);
    OrderDTO getOrderDetails(GetOrderQuery query);
    Page<OrderSummaryDTO> listCustomerOrders(ListCustomerOrdersQuery query);
}