package com.example.inventory.factory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryHandlerFactory {

    private final List<InventoryHandler> handlers;

    public InventoryHandler getHandler(String type) {
        return handlers.stream()
                .filter(h -> h.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No handler for type: " + type));
    }
}