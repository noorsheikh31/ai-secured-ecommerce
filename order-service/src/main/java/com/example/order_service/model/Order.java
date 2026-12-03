package com.example.order_service.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection="orders")
public class Order {

    @Id
    private String id;
     private  String userEmail;
     private List<OrderItem> items=new ArrayList<>();

     private BigDecimal totalAmount;
     private OrderStatus status;
     private Instant createdAt;
     private Instant updatedAt;


}

