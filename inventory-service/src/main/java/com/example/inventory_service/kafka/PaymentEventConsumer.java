
package com.example.inventory_service.kafka;

import com.example.inventory_service.dto.InventoryResultEvent;
import com.example.inventory_service.dto.PaymentProcessedEvent;
import com.example.inventory_service.model.StockReservation;
import com.example.inventory_service.service.InventoryService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentEventConsumer {

    private final InventoryService inventoryService;
    private final InventoryEventProducer eventProducer;

    public PaymentEventConsumer(
            InventoryService inventoryService,
            InventoryEventProducer eventProducer) {

        this.inventoryService = inventoryService;
        this.eventProducer = eventProducer;
    }

    @KafkaListener(
            topics = "payment-processed",
            groupId = "inventory-service-group"
    )
    public void consumePaymentEvent(PaymentProcessedEvent event) {

        System.out.println("========== PAYMENT EVENT RECEIVED ==========");
        System.out.println("Payment ID: " + event.paymentId());
        System.out.println("Order ID: " + event.orderId());
        System.out.println("Payment Status: " + event.status());

        // Inventory must only be reserved after successful payment
        if (!"SUCCESS".equalsIgnoreCase(event.status())) {

            System.out.println(
                    "Payment unsuccessful. Stock will not be reserved.");

            return;
        }

        try {

            StockReservation reservation =
                    inventoryService.reserveStock(event);

            InventoryResultEvent resultEvent =
                    new InventoryResultEvent(
                            event.orderId(),
                            event.customerEmail(),
                            reservation.getStatus(),
                            reservation.getStatus().equals("RESERVED")
                                    ? "Stock successfully reserved"
                                    : "Insufficient stock or invalid order",
                            Instant.now()
                    );

            if ("RESERVED".equals(reservation.getStatus())) {

                eventProducer.publishInventoryReserved(resultEvent);

            } else {

                eventProducer.publishInventoryFailed(resultEvent);
            }

        } catch (Exception exception) {

            System.err.println("Inventory processing error");
            exception.printStackTrace();

            // Do not silently acknowledge a failed processing attempt.
            throw exception;
        }
    }
}
