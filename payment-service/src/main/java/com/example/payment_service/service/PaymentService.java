package com.example.payment_service.service;

import com.example.payment_service.event.OrderCreatedEvent;
import com.example.payment_service.event.OrderItemEvent;
import com.example.payment_service.event.PaymentProcessedEvent;

import com.example.payment_service.model.Payment;
import com.example.payment_service.model.PaymentStatus;

import com.example.payment_service.repository.PaymentRepository;

import com.example.payment_service.producer.PaymentEventProducer;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentEventProducer paymentEventProducer) {

        this.paymentRepository = paymentRepository;

        this.paymentEventProducer = paymentEventProducer;
    }

    public void processPayment(OrderCreatedEvent event) {

        System.out.println("Processing payment...");

        // 1. Check duplicate order
        if (event.orderId() == null || event.orderId().isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID cannot be null or empty"
            );
        }

        if (paymentRepository.existsByOrderId(event.orderId())) {

            System.out.println(
                    "Payment already exists for order: "
                            + event.orderId()
            );

            return;
        }

        // 2. Create payment object

        Payment payment = new Payment();

        payment.setOrderId(event.orderId());

        payment.setCustomerEmail(event.customerEmail());

        payment.setAmount(event.totalAmount());

        payment.setPaymentMethod("SIMULATED");

        payment.setCreatedAt(Instant.now());

        // 3. Simulate payment processing

        if (event.totalAmount() == null
                || event.totalAmount().signum() <= 0) {

            payment.setStatus(PaymentStatus.FAILED);

        } else {

            payment.setStatus(PaymentStatus.SUCCESS);
        }

        // 4. Save payment in MongoDB

        Payment savedPayment = paymentRepository.save(payment);

        System.out.println(
                "Payment saved: " + savedPayment.getId()
        );

        // 5. Create payment event

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one item"
            );
        }

        List<OrderItemEvent> items = event.items().stream()
                .map(item -> new OrderItemEvent(
                        item.productId(),
                        item.productName(),
                        item.quantity()//www.linkedin.com/in/noor-saba-65405330a/
                ))
                .toList();


        PaymentProcessedEvent paymentEvent =
                new PaymentProcessedEvent(

                        savedPayment.getId(),

                        savedPayment.getOrderId(),

                        savedPayment.getCustomerEmail(),

                        savedPayment.getAmount(),

                        savedPayment.getStatus().name(),

                        savedPayment.getStatus()
                                == PaymentStatus.SUCCESS
                                ? "Payment completed successfully"
                                : "Payment failed",
                        items
                );

        // 6. Publish event to Kafka

        paymentEventProducer.publishPaymentEvent(paymentEvent);

    }
}
