package com.example.inclassassignment.controller;

import com.example.inclassassignment.dto.CreateOrderRequest;
import com.example.inclassassignment.dto.OrderResponse;
import com.example.inclassassignment.model.Order;
import com.example.inclassassignment.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    public ResponseEntity<?> submitOrder(@RequestBody CreateOrderRequest req) {
        try {
            Order purchase = orderService.createOrder(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(purchase);
        } catch (RuntimeException err) {
            return ResponseEntity.badRequest().body(err.getMessage());
        }
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderInfo(@PathVariable String orderId) {
        try {
            OrderResponse info = orderService.getOrderById(orderId);
            return ResponseEntity.ok(info);
        } catch (RuntimeException err) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getUserPurchaseHistory(@PathVariable String userId) {
        try {
            List<OrderResponse> history = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(history);
        } catch (RuntimeException err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
