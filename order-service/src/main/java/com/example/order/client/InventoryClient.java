package com.example.order.client;

import com.example.order.dto.InventoryUpdateResultDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class InventoryClient {

    private final WebClient webClient;

    public InventoryClient(@Value("${inventory.service.url}") String inventoryBaseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(inventoryBaseUrl)
                .build();
    }

    public InventoryUpdateResultDto reserveInventory(String productId, int quantity) {
        return webClient.post()
                .uri("/inventory/update")
                .body(Mono.just(new ReserveRequest(productId, quantity)), ReserveRequest.class)
                .retrieve()
                .bodyToMono(InventoryUpdateResultDto.class)
                .block();
    }

    private record ReserveRequest(String productId, int quantity) {
    }
}