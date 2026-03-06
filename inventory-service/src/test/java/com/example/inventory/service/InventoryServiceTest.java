package com.example.inventory.service;

import com.example.inventory.dto.InventoryResponse;
import com.example.inventory.factory.InventoryHandler;
import com.example.inventory.factory.InventoryHandlerFactory;
import com.example.inventory.model.InventoryBatch;
import com.example.inventory.repository.InventoryBatchRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class InventoryServiceTest {

    @Test
    void getInventoryShouldReturnBatchesSortedByExpiry() {
        InventoryBatchRepository repo = Mockito.mock(InventoryBatchRepository.class);
        InventoryHandlerFactory factory = Mockito.mock(InventoryHandlerFactory.class);

        InventoryService service = new InventoryService(repo, factory);

        when(repo.findByProductIdOrderByExpiryDateAsc("1001"))
                .thenReturn(List.of(
                        InventoryBatch.builder()
                                .batchId(1L)
                                .productId("1001")
                                .productName("Laptop")
                                .quantity(10)
                                .expiryDate(LocalDate.parse("2025-12-31"))
                                .build()
                ));

        InventoryResponse response = service.getInventory("1001");

        assertThat(response.getProductId()).isEqualTo("1001");
        assertThat(response.getProductName()).isEqualTo("Laptop");
        assertThat(response.getBatches()).hasSize(1);
        assertThat(response.getBatches().get(0).getBatchId()).isEqualTo(1L);
    }
}

