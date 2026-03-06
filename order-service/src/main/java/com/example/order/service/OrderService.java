package com.example.order.service;

import com.example.order.dto.InventoryUpdateResultDto;
import com.example.order.dto.OrderResponse;
import com.example.order.client.InventoryClient;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Transactional
    public OrderResponse placeOrder(String productId, Integer quantity) {

        InventoryUpdateResultDto inventoryResult =
                inventoryClient.reserveInventory(productId, quantity);

        Order order = Order.builder()
                .orderId(UUID.randomUUID().toString())
                .productId(productId)
                .productName(inventoryResult.getProductName() != null ? inventoryResult.getProductName() : "")
                .quantity(quantity)
                .status("PLACED")
                .createdAt(Instant.now())
                .build();

        Order saved = orderRepository.save(order);

        return OrderResponse.builder()
                .orderId(saved.getOrderId())
                .productId(saved.getProductId())
                .productName(saved.getProductName())
                .quantity(saved.getQuantity())
                .status(saved.getStatus())
                .reservedFromBatchIds(inventoryResult.getReservedFromBatchIds())
                .message("Order placed. Inventory reserved.")
                .build();
    }
}