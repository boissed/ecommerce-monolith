package com.ecommerce.shipping.infrastructure.messaging;

import com.ecommerce.customer.application.CustomerApplicationService;
import com.ecommerce.customer.application.CustomerResponse;
import com.ecommerce.customer.application.GetCustomerByIdQuery;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.order.application.GetOrderQuery;
import com.ecommerce.order.application.OrderDTO;
import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shipping.application.CreateShipmentCommand;
import com.ecommerce.shipping.application.ShipmentApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShippingEventListener Unit Tests")
class ShippingEventListenerTest {

    @Mock
    private ShipmentApplicationService shipmentService;

    @Mock
    private OrderService orderService;

    @Mock
    private CustomerApplicationService customerService;

    private ShippingEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new ShippingEventListener(shipmentService, orderService, customerService);
    }

    @Test
    @DisplayName("2.1 - Should create shipment with customer address when OrderConfirmedEvent is handled")
    void should_create_shipment_when_order_confirmed() {
        // Given
        OrderId orderId = new OrderId("1001");
        CustomerId customerId = new CustomerId(10L);
        StoreId storeId = new StoreId(1L);
        OrderConfirmedEvent event = new OrderConfirmedEvent(orderId);

        OrderDTO orderDTO = new OrderDTO(
                orderId,
                customerId,
                storeId,
                OrderStatus.CONFIRMED,
                new Money(new BigDecimal("100.00")),
                List.of()
        );

        CustomerResponse customerResponse = new CustomerResponse(
                customerId,
                "john.doe@example.com",
                "John Doe"
        );

        when(orderService.getOrderDetails(any(GetOrderQuery.class))).thenReturn(orderDTO);
        when(customerService.getCustomerById(new GetCustomerByIdQuery(customerId))).thenReturn(customerResponse);

        // When
        listener.handleOrderConfirmed(event);

        // Then
        verify(orderService).getOrderDetails(new GetOrderQuery(orderId, null));
        verify(customerService).getCustomerById(new GetCustomerByIdQuery(customerId));

        ArgumentCaptor<CreateShipmentCommand> commandCaptor = ArgumentCaptor.forClass(CreateShipmentCommand.class);
        verify(shipmentService).createShipment(commandCaptor.capture());

        CreateShipmentCommand capturedCommand = commandCaptor.getValue();
        assertThat(capturedCommand.storeId()).isEqualTo(storeId);
        assertThat(capturedCommand.customerId()).isEqualTo(customerId);
        assertThat(capturedCommand.deliveryAddress()).isEqualTo("Delivery Address for John Doe");
    }
}