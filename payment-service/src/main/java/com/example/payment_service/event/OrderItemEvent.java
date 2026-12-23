package com.example.payment_service.event;


public record OrderItemEvent(
        String productId,
        String productName,
        int quantity
) {
}
