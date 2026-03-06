package com.example.inventory.service;

import com.example.inventory.dto.InventoryBatchDto;
import com.example.inventory.dto.InventoryResponse;
import com.example.inventory.dto.InventoryUpdateRequest;
import com.example.inventory.dto.InventoryUpdateResult;
import com.example.inventory.factory.InventoryHandler;
import com.example.inventory.factory.InventoryHandlerFactory;
import com.example.inventory.model.InventoryBatch;
import com.example.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private static final String OPERATION_RESERVE = "RESERVE";

    private final InventoryBatchRepository repository;
    private final InventoryHandlerFactory handlerFactory;

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(String productId) {
        List<InventoryBatch> batches =
                repository.findByProductIdOrderByExpiryDateAsc(productId);

        if (batches.isEmpty()) {
            return InventoryResponse.builder()
                    .productId(productId)
                    .productName(null)
                    .batches(List.of())
                    .build();
        }

        String productName = batches.get(0).getProductName();

        List<InventoryBatchDto> batchDtos = batches.stream()
                .map(b -> InventoryBatchDto.builder()
                        .batchId(b.getBatchId())
                        .quantity(b.getQuantity())
                        .expiryDate(b.getExpiryDate())
                        .build())
                .collect(Collectors.toList());

        return InventoryResponse.builder()
                .productId(productId)
                .productName(productName)
                .batches(batchDtos)
                .build();
    }

    @Transactional
    public InventoryUpdateResult updateInventory(InventoryUpdateRequest request) {
        InventoryHandler handler = handlerFactory.getHandler(OPERATION_RESERVE);
        return handler.handle(request);
    }
}