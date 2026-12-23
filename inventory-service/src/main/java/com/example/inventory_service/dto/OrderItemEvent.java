

package com.example.inventory_service.dto;

public record OrderItemEvent(
        String productId,
        String productName,
        int quantity
) {
}
