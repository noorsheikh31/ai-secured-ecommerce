package com.example.order_service.service;


import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.dto.OrderItemRequest;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.event.OrderItemEvent;
import com.example.order_service.model.Order;
import com.example.order_service.model.OrderItem;
import com.example.order_service.model.OrderStatus;
import com.example.order_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;//used to connnect another microserices through http request
    private final String productServiceUrl;

    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository,@Value("${services.product-service.url}") String productServiceUrl,OrderEventProducer orderEventProducer){
        this.orderRepository=orderRepository;
        this.productServiceUrl=productServiceUrl;
        this.restTemplate=new RestTemplate();
        this.orderEventProducer=orderEventProducer;
    }

    public Order createOrder(CreateOrderRequest request, String userEmail){
        Set<String> productIds=new HashSet<>();
        List<OrderItem> items=new ArrayList<>();
        BigDecimal total= BigDecimal.ZERO;
        System.out.println("order is coming");

        for (OrderItemRequest requestedItem : request.items()) {

            if (!productIds.add(requestedItem.productId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate product IDs are not allowed");
            }

            ProductResponse product;

            try {
                product = restTemplate.getForObject(
                        productServiceUrl + "/products/{id}",
                        ProductResponse.class,
                        requestedItem.productId());
            } catch (RestClientException ex) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Unable to verify product with Product Service");
            }

            if (product == null
                    || product.id() == null
                    || !product.id().equals(
                    requestedItem.productId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid product response");
            }

            if (!Boolean.TRUE.equals(product.active())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product is inactive: " + product.id());
            }

            if (product.name() == null
                    || product.price() == null
                    || product.price().signum() < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Product has invalid name or price");
            }

            BigDecimal lineTotal = product.price()
                    .multiply(BigDecimal.valueOf(
                            requestedItem.quantity()));

            items.add(new OrderItem(
                    product.id(),
                    product.name(),
                    requestedItem.quantity(),
                    product.price()));

            total = total.add(lineTotal);
        }
        System.out.println("order reached");
        Instant now = Instant.now();

        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setItems(items);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        System.out.println("order has reached");


        System.out.println("order publish msg");
        Order savedOrder= orderRepository.save(order);
        List<OrderItemEvent> eventItems = savedOrder.getItems()
                .stream()
                .map(item -> new OrderItemEvent(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity()
                ))
                .toList();
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getUserEmail(),

                savedOrder.getTotalAmount(),
                savedOrder.getStatus().name(),
                eventItems
        );
        orderEventProducer.publishOrderCreatedEvent(event);
        return savedOrder;
    }

    public List<Order> getMyOrders(String userEmail) { //return all orders by a customer
        return orderRepository
                .findByUserEmailOrderByCreatedAtDesc(userEmail);
    }

    public Order getMyOrderById( //particular order related to particular customer
            String orderId,
            String userEmail) {

        Order order = findOrder(orderId);//search mongodb using order id

        if (!order.getUserEmail().equals(userEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another customer's order");
        }

        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    } //only accessible by admin

    public Order getOrderById(String orderId) {
        return findOrder(orderId);
    }

    public Order updateStatus(
            String orderId,
            OrderStatus newStatus) {

        Order order = findOrder(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This order cannot be updated");
        }

        boolean validTransition = switch (order.getStatus()) {
            case PLACED -> newStatus == OrderStatus.CONFIRMED
                    || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.SHIPPED
                    || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order status transition");
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());

        return orderRepository.save(order);
    }

    public void cancelMyOrder(
            String orderId,
            String userEmail) {

        Order order = getMyOrderById(orderId, userEmail);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only placed orders can be cancelled by customers");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
    }

    private Order findOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"));
    }
}




