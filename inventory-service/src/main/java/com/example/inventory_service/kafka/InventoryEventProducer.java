
package com.example.inventory_service.kafka;

import com.example.inventory_service.dto.InventoryResultEvent;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class InventoryEventProducer {

    private final KafkaTemplate<String, InventoryResultEvent> kafkaTemplate;

    public InventoryEventProducer(
            KafkaTemplate<String, InventoryResultEvent> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishInventoryReserved(
            InventoryResultEvent event) {

        kafkaTemplate.send(
                "inventory-reserved",
                event.orderId(),
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {
                System.out.println(
                        "Inventory reserved event published: "
                                + event.orderId());
            } else {
                System.err.println(
                        "Failed to publish inventory-reserved event");
                exception.printStackTrace();
            }
        });
    }

    public void publishInventoryFailed(
            InventoryResultEvent event) {

        kafkaTemplate.send(
                "inventory-failed",
                event.orderId(),
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {
                System.out.println(
                        "Inventory failed event published: "
                                + event.orderId());
            } else {
                System.err.println(
                        "Failed to publish inventory-failed event");
                exception.printStackTrace();
            }
        });
    }
}
