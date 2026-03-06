package com.example.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryUpdateResult {
    private String productId;
    private String productName;
    private int requestedQuantity;
    private int reservedQuantity;
    private List<Long> reservedFromBatchIds;
    private String message;
}

