package com.example.order_service.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItem {
    private String productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;

    public OrderItem(String productId,String productName,int quantity,BigDecimal unitPrice){
        this.productId=productId;
        this.productName=productName;
        this.quantity=quantity;
        this.unitPrice=unitPrice;
    }
}
