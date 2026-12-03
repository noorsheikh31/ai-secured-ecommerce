
package com.example.payment_service.consumer;

import com.example.payment_service.event.OrderCreatedEvent;

import com.example.payment_service.service.PaymentService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    private final PaymentService paymentService;

    public OrderEventConsumer(PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @KafkaListener(
            topics = "order-created",
            groupId = "payment-service-group"
    )
    public void consumeOrderCreatedEvent(
            OrderCreatedEvent event) {

        System.out.println(
                "========== ORDER EVENT RECEIVED =========="
        );

        System.out.println("Order ID: " + event.orderId());

        System.out.println("Customer: " + event.customerEmail());

        System.out.println("Amount: " + event.totalAmount());

        // Process payment

        paymentService.processPayment(event);

        System.out.println(
                "========== PAYMENT PROCESSING FINISHED =========="
        );
    }
}