
package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryResponse;
import com.example.inventory_service.dto.OrderItemEvent;
import com.example.inventory_service.dto.PaymentProcessedEvent;
import com.example.inventory_service.dto.StockUpdateRequest;
import com.example.inventory_service.model.Inventory;
import com.example.inventory_service.model.StockReservation;
import com.example.inventory_service.repository.InventoryRepository;
import com.example.inventory_service.repository.StockReservationRepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockReservationRepository reservationRepository;
    private final MongoTemplate mongoTemplate;

    public InventoryService(
            InventoryRepository inventoryRepository,
            StockReservationRepository reservationRepository,
            MongoTemplate mongoTemplate) {

        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // 1. Add new product stock
    public InventoryResponse addStock(StockUpdateRequest request) {

        if (request.quantity() < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative");
        }

        Inventory inventory = inventoryRepository
                .findByProductId(request.productId())
                .orElseGet(() -> new Inventory(
                        request.productId(),
                        request.productName(),
                        0
                ));

        inventory.setProductName(request.productName());

        inventory.setAvailableQuantity(
                inventory.getAvailableQuantity() + request.quantity());

        inventory.setUpdatedAt(Instant.now());

        Inventory saved = inventoryRepository.save(inventory);

        return toResponse(saved);
    }

    // 2. Get stock for a product
    public InventoryResponse getStock(String productId) {

        Inventory inventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + productId));

        return toResponse(inventory);
    }

    // 3. Reserve stock after successful payment
    public StockReservation reserveStock(PaymentProcessedEvent event) {

        if (event.orderId() == null || event.orderId().isBlank()) {
            throw new IllegalArgumentException("Order ID is missing");
        }

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order contains no inventory items");
        }

        // Prevent duplicate event processing
        if (reservationRepository.existsByOrderId(event.orderId())) {
            return reservationRepository.findByOrderId(event.orderId())
                    .orElseThrow();
        }

        List<StockReservation.ReservedItem> reservedItems =
                new ArrayList<>();

        List<OrderItemEvent> items = event.items();

        // Validate all items before changing stock
        for (OrderItemEvent item : items) {

            if (item.productId() == null || item.productId().isBlank()
                    || item.quantity() <= 0) {

                return saveFailedReservation(event);
            }
        }

        // Reserve each product atomically
        for (OrderItemEvent item : items) {

            Query query = new Query();

            query.addCriteria(
                    Criteria.where("productId").is(item.productId())
                            .and("availableQuantity")
                            .gte(item.quantity())
            );

            Update update = new Update()
                    .inc("availableQuantity", -item.quantity())
                    .inc("reservedQuantity", item.quantity())
                    .set("updatedAt", Instant.now());

            Inventory updated = mongoTemplate.findAndModify(
                    query,
                    update,
                    FindAndModifyOptions.options().returnNew(true),
                    Inventory.class
            );

            if (updated == null) {

                // Restore previously reserved items
                releaseReservedItems(reservedItems);

                return saveFailedReservation(event);
            }

            reservedItems.add(
                    new StockReservation.ReservedItem(
                            item.productId(),
                            item.quantity()
                    )
            );
        }

        // All products successfully reserved
        StockReservation reservation = new StockReservation();

        reservation.setOrderId(event.orderId());
        reservation.setCustomerEmail(event.customerEmail());
        reservation.setItems(reservedItems);
        reservation.setStatus("RESERVED");
        reservation.setCreatedAt(Instant.now());

        return reservationRepository.save(reservation);
    }

    // 4. Roll back stock when reservation fails
    private void releaseReservedItems(
            List<StockReservation.ReservedItem> items) {

        for (StockReservation.ReservedItem item : items) {

            Query query = new Query(
                    Criteria.where("productId").is(item.getProductId())
                            .and("reservedQuantity")
                            .gte(item.getQuantity())
            );

            Update update = new Update()
                    .inc("availableQuantity", item.getQuantity())
                    .inc("reservedQuantity", -item.getQuantity())
                    .set("updatedAt", Instant.now());

            mongoTemplate.updateFirst(
                    query,
                    update,
                    Inventory.class
            );
        }
    }

    // 5. Save failed reservation
    private StockReservation saveFailedReservation(
            PaymentProcessedEvent event) {

        StockReservation reservation = new StockReservation();

        reservation.setOrderId(event.orderId());
        reservation.setCustomerEmail(event.customerEmail());
        reservation.setItems(new ArrayList<>());
        reservation.setStatus("FAILED");
        reservation.setCreatedAt(Instant.now());

        return reservationRepository.save(reservation);
    }

    private InventoryResponse toResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getProductName(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity()
        );
    }
}
