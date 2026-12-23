
package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentProcessedEvent(
        String paymentId,
        String orderId,
        String customerEmail,
        BigDecimal amount,
        String status,
        String message,
        List<OrderItemEvent> items
) {
}
