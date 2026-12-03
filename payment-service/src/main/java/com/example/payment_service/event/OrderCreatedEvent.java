package com.example.payment_service.event;

import java.math.BigDecimal;

public record OrderCreatedEvent(

        String orderId,

        String customerEmail,

        String productId,

        int quantity,

        BigDecimal totalAmount,

        String status

) {}