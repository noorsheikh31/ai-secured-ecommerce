
package com.example.inventory_service.controller;

import com.example.inventory_service.dto.InventoryResponse;
import com.example.inventory_service.dto.StockUpdateRequest;
import com.example.inventory_service.service.InventoryService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Get stock for a product
    @GetMapping("/{productId}")
    public InventoryResponse getStock(
            @PathVariable String productId) {

        return inventoryService.getStock(productId);
    }

    // Add stock for a product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse addStock(
            @RequestBody StockUpdateRequest request) {

        return inventoryService.addStock(request);
    }
}