
package com.example.fulfillment_service.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "fulfillments")
public class Fulfillment {

    @Id
    private String id;

    private String orderId;

    private String customerEmail;

    private String status;

    private Instant createdAt;

    private Instant updatedAt;
}