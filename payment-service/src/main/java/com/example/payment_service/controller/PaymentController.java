
package com.example.payment_service.controller;

import com.example.payment_service.model.Payment;

import com.example.payment_service.repository.PaymentRepository;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;

    public PaymentController(
            PaymentRepository paymentRepository) {

        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(
            @PathVariable String orderId) {

        return paymentRepository.findByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}