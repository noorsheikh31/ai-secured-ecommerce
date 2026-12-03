
package com.example.payment_service.event;

import java.math.BigDecimal;

public record PaymentProcessedEvent(

        String paymentId,

        String orderId,

        String customerEmail,

        BigDecimal amount,

        String status,

        String message

) {}