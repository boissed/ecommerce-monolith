package com.ecommerce.shipping.infrastructure.messaging;

import com.ecommerce.customer.application.CustomerApplicationService;
import com.ecommerce.customer.application.CustomerResponse;
import com.ecommerce.customer.application.GetCustomerByIdQuery;
import com.ecommerce.order.application.GetOrderQuery;
import com.ecommerce.order.application.OrderDTO;
import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.shipping.application.CreateShipmentCommand;
import com.ecommerce.shipping.application.ShipmentApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ShippingEventListener {

    private final ShipmentApplicationService shipmentService;
    private final OrderService orderService;
    private final CustomerApplicationService customerService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderConfirmed(OrderConfirmedEvent event) {
        OrderDTO order = orderService.getOrderDetails(new GetOrderQuery(event.orderId(), null));
        CustomerResponse customer = customerService.getCustomerById(new GetCustomerByIdQuery(order.customerId()));

        String deliveryAddress = "Delivery Address for " + customer.fullName();

        shipmentService.createShipment(new CreateShipmentCommand(
                order.storeId(),
                order.customerId(),
                deliveryAddress
        ));
    }
}