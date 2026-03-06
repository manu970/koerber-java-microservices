package com.example.inventory.factory;

import com.example.inventory.dto.InventoryUpdateRequest;
import com.example.inventory.dto.InventoryUpdateResult;
import com.example.inventory.model.InventoryBatch;
import com.example.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultInventoryHandler implements InventoryHandler {

    private static final String OPERATION_RESERVE = "RESERVE";

    private final InventoryBatchRepository repository;

    @Override
    public boolean supports(String operation) {
        return OPERATION_RESERVE.equalsIgnoreCase(operation);
    }

    @Override
    @Transactional
    public InventoryUpdateResult handle(InventoryUpdateRequest request) {
        List<InventoryBatch> batches =
                repository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

        int remaining = request.getQuantity();
        List<Long> reservedBatchIds = new ArrayList<>();

        for (InventoryBatch batch : batches) {
            if (remaining <= 0) {
                break;
            }
            if (batch.getQuantity() <= 0) {
                continue;
            }

            int toReserve = Math.min(batch.getQuantity(), remaining);
            if (toReserve > 0) {
                batch.setQuantity(batch.getQuantity() - toReserve);
                remaining -= toReserve;
                reservedBatchIds.add(batch.getBatchId());
            }
        }

        if (remaining > 0) {
            throw new IllegalStateException("Insufficient inventory for product " + request.getProductId());
        }

        repository.saveAll(batches);

        String productName = batches.isEmpty() ? null : batches.get(0).getProductName();
        int reserved = request.getQuantity();
        return InventoryUpdateResult.builder()
                .productId(request.getProductId())
                .productName(productName)
                .requestedQuantity(request.getQuantity())
                .reservedQuantity(reserved)
                .reservedFromBatchIds(reservedBatchIds)
                .message("Inventory reserved.")
                .build();
    }
}