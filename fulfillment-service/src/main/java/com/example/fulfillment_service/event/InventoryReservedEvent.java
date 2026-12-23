
package com.example.fulfillment_service.event;

public record InventoryReservedEvent(
        String orderId,
        String customerEmail
) {}
