
package com.example.inventory_service.dto;

public record StockUpdateRequest(
        String productId,
        String productName,
        int quantity
) {
}
