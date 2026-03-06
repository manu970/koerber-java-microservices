package com.example.order.service;

import com.example.order.client.InventoryClient;
import com.example.order.dto.InventoryUpdateResultDto;
import com.example.order.dto.OrderResponse;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Test
    void placeOrderShouldReserveInventoryAndPersistOrder() {
        OrderRepository repo = Mockito.mock(OrderRepository.class);
        InventoryClient client = Mockito.mock(InventoryClient.class);

        OrderService service = new OrderService(repo, client);

        when(client.reserveInventory("1002", 3))
                .thenReturn(InventoryUpdateResultDto.builder()
                        .productId("1002")
                        .requestedQuantity(3)
                        .reservedQuantity(3)
                        .reservedFromBatchIds(List.of(3L))
                        .message("Inventory reserved.")
                        .build());

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        when(repo.save(orderCaptor.capture()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = service.placeOrder("1002", 3);

        assertThat(response.getProductId()).isEqualTo("1002");
        assertThat(response.getQuantity()).isEqualTo(3);
        assertThat(response.getStatus()).isEqualTo("PLACED");
        assertThat(response.getReservedFromBatchIds()).containsExactly(3L);
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo("PLACED");
    }
}

