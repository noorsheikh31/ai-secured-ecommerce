package com.example.order_service.event;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreatedEvent (
    String orderId,
    String customerEmail,

    BigDecimal totalAmount,
    String status,
    List<OrderItemEvent> items
){}
