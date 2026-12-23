
package com.example.inventory_service.dto;

public record InventoryResponse(
        String productId,
        String productName,
        int availableQuantity,
        int reservedQuantity
) {
}