package com.example.inventory.controller;

import com.example.inventory.dto.InventoryResponse;
import com.example.inventory.dto.InventoryUpdateRequest;
import com.example.inventory.dto.InventoryUpdateResult;
import com.example.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable String productId) {
        return ResponseEntity.ok(inventoryService.getInventory(productId));
    }

    @PostMapping("/update")
    public ResponseEntity<InventoryUpdateResult> updateInventory(
            @RequestBody InventoryUpdateRequest request) {
        InventoryUpdateResult result = inventoryService.updateInventory(request);
        return ResponseEntity.ok(result);
    }
}