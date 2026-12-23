package com.example.order_service.event;



public record OrderItemEvent(
        String productId,
        String productName,
        int quantity
) {}
