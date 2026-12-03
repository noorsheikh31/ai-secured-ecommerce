package com.example.product_service.consumer;

import com.example.product_service.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    @KafkaListener(
            topics="order-created",
            groupId="product-service-group"
    )
    public void consumerOrderCreatedEvent(OrderCreatedEvent event){
        System.out.println("kafka event recieved");
        System.out.println("Order ID: " + event.orderId());

        System.out.println("Customer Email: " + event.customerEmail());

        System.out.println("Product ID: " + event.productId());

        System.out.println("Quantity: " + event.quantity());

        System.out.println("Total Amount: " + event.totalAmount());

        System.out.println("Status: " + event.status());

        System.out.println("==========================================");
    }
}
