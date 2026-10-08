package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;

public interface OrderService {
    OrderId placeOrder(PlaceOrderCommand command);
    void confirmOrder(ConfirmOrderCommand command);
    void cancelOrder(CancelOrderCommand command);
    OrderDTO getOrderDetails(GetOrderQuery query);
}