
package com.example.fulfillment_service.controller;

import com.example.fulfillment_service.model.Fulfillment;
import com.example.fulfillment_service.repository.FulfillmentRepository;

import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/fulfillments")
public class FulfillmentController {

    private final FulfillmentRepository repository;

    public FulfillmentController(FulfillmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{orderId}")
    public Fulfillment getFulfillment(@PathVariable String orderId) {

        return repository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Fulfillment not found"));
    }

    @GetMapping
    public List<Fulfillment> getAllFulfillments() {
        return repository.findAll();
    }

    @PutMapping("/{orderId}/status")
    public Fulfillment updateStatus(
            @PathVariable String orderId,
            @RequestParam String status) {

        Fulfillment fulfillment = repository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Fulfillment not found"));

        fulfillment.setStatus(status);
        fulfillment.setUpdatedAt(java.time.Instant.now());

        return repository.save(fulfillment);
    }
}