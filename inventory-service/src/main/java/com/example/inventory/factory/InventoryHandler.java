package com.example.inventory.factory;

import com.example.inventory.dto.InventoryUpdateRequest;
import com.example.inventory.dto.InventoryUpdateResult;

public interface InventoryHandler {

    boolean supports(String operation);

    InventoryUpdateResult handle(InventoryUpdateRequest request);
}