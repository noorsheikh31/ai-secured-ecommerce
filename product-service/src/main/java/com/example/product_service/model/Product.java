package com.example.product_service.model;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Document(collection="products")
public class Product {

    @Id
    private String id;

    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private String imageUrl;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    public Product(String name,String description,String category,BigDecimal price,String imageUrl){
        this.name=name;
        this.description=description;
        this.category=category;
        this.price=price;
        this.imageUrl=imageUrl;
        this.active=true;
    }

}
