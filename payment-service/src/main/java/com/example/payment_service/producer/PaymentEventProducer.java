
package com.example.payment_service.producer;

import com.example.payment_service.event.PaymentProcessedEvent;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private final KafkaTemplate<String, PaymentProcessedEvent>
            kafkaTemplate;

    public PaymentEventProducer(
            KafkaTemplate<String, PaymentProcessedEvent> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentEvent(
            PaymentProcessedEvent event) {

        kafkaTemplate.send(
                "payment-processed",
                event.orderId(),
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {

                System.out.println(
                        "Payment event published successfully!"
                );

                System.out.println(
                        "Order ID: " + event.orderId()
                );

            } else {

                System.out.println(
                        "Payment event publishing failed!"
                );

                exception.printStackTrace();
            }
        });
    }
}
