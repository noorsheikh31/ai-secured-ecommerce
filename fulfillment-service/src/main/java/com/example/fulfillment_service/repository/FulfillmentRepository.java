package com.example.fulfillment_service.repository;

import com.example.fulfillment_service.model.Fulfillment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FulfillmentRepository
        extends MongoRepository<Fulfillment, String> {

    Optional<Fulfillment> findByOrderId(String orderId);
}