
package com.example.inventory_service.repository;

import com.example.inventory_service.model.StockReservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface StockReservationRepository
        extends MongoRepository<StockReservation, String> {

    Optional<StockReservation> findByOrderId(String orderId);

    boolean existsByOrderId(String orderId);
}
