package com.example.inclassassignment.controller;

import com.example.inclassassignment.dto.PaymentRequest;
import com.example.inclassassignment.model.Payment;
import com.example.inclassassignment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    @PostMapping("/create")
    public ResponseEntity<?> initiatePayment(@RequestBody PaymentRequest req) {
        try {
            Payment txn = paymentService.createPayment(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(txn);
        } catch (RuntimeException err) {
            return ResponseEntity.badRequest().body(err.getMessage());
        }
    }
    
    @GetMapping("/{paymentId}")
    public ResponseEntity<?> fetchPaymentStatus(@PathVariable String paymentId) {
        try {
            Payment txn = paymentService.getPaymentById(paymentId);
            return ResponseEntity.ok(txn);
        } catch (RuntimeException err) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getTransactionForOrder(@PathVariable String orderId) {
        try {
            Payment txn = paymentService.getPaymentByOrderId(orderId);
            return ResponseEntity.ok(txn);
        } catch (RuntimeException err) {
            return ResponseEntity.notFound().build();
        }
    }
}
