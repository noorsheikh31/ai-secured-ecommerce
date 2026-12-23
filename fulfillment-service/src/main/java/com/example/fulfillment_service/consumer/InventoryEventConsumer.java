
package com.example.fulfillment_service.consumer;

import com.example.fulfillment_service.event.InventoryReservedEvent;
import com.example.fulfillment_service.model.Fulfillment;
import com.example.fulfillment_service.repository.FulfillmentRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class InventoryEventConsumer {

    private final FulfillmentRepository repository;

    public InventoryEventConsumer(FulfillmentRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(
            topics = "inventory-reserved",
            groupId = "fulfillment-service-group"
    )
    public void consume(InventoryReservedEvent event) {

        if (repository.findByOrderId(event.orderId()).isPresent()) {
            return;
        }

        Fulfillment fulfillment = new Fulfillment();

        fulfillment.setOrderId(event.orderId());
        fulfillment.setCustomerEmail(event.customerEmail());
        fulfillment.setStatus("PACKING");
        fulfillment.setCreatedAt(Instant.now());
        fulfillment.setUpdatedAt(Instant.now());

        repository.save(fulfillment);

        System.out.println(
                "Fulfillment created for order: " + event.orderId()
        );
    }
}