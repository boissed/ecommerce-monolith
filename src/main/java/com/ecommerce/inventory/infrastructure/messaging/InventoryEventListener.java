
package com.ecommerce.inventory.infrastructure.messaging;

import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.ReduceStockCommand;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.order.application.GetOrderQuery;
import com.ecommerce.order.application.OrderDTO;
import com.ecommerce.order.application.OrderItemDTO;
import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class InventoryEventListener {

    private final InventoryApplicationService inventoryService;
    private final OrderService orderService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderConfirmed(OrderConfirmedEvent event) {
        OrderDTO order = orderService.getOrderDetails(new GetOrderQuery(event.orderId(), null));
        StoreId storeId = order.storeId();

        for (OrderItemDTO item : order.items()) {
            inventoryService.reduceStock(new ReduceStockCommand(
                    storeId,
                    item.productId(),
                    item.quantity()
            ));
        }
    }
}