
package com.example.inventory_service.dto;

import java.time.Instant;

public record InventoryResultEvent(
        String orderId,
        String customerEmail,
        String status,
        String message,
        Instant processedAt
) {
}