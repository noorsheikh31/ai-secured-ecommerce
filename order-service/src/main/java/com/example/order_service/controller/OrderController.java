package com.example.order_service.controller;


import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.dto.UpdateOrderStatusRequest;
import com.example.order_service.model.Order;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private  final OrderService orderService;
    public OrderController(OrderService orderService){
        this.orderService=orderService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public Order createOrder(@Valid @RequestBody CreateOrderRequest request, Authentication authentication){
        System.out.println("order has came");
        return orderService.createOrder(request, authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public Order getOrderById(@PathVariable String id,Authentication authentication){
        if(authentication.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"))){
            return orderService.getOrderById(id);
        }
        return orderService.getOrderById(authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Order> getAllOrders(){
        return orderService.getAllOrders();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE')")
    public Order updateStatus(@PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest request){
        return orderService.updateStatus(id,request.status());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public void cancelOrder(@PathVariable String id,Authentication authentication){
        orderService.cancelMyOrder(id, authentication.getName());
    }
}
