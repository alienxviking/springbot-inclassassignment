package com.example.inclassassignment.service;

import com.example.inclassassignment.dto.PaymentRequest;
import com.example.inclassassignment.model.Order;
import com.example.inclassassignment.model.Payment;
import com.example.inclassassignment.repository.OrderRepository;
import com.example.inclassassignment.repository.PaymentRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate;
    
    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                         OrderService orderService, RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.restTemplate = restTemplate;
    }
    
    public Payment createPayment(PaymentRequest request) {
        Order order = validateOrderForPayment(request.getOrderId());
        Payment txn = buildPaymentTransaction(request, order);
        Payment stored = paymentRepository.save(txn);
        triggerAsyncMockPaymentProcess(stored);
        return stored;
    }
    
    private Order validateOrderForPayment(String oid) {
        Order o = orderRepository.findById(oid)
                .orElseThrow(() -> new RuntimeException("Order not found: " + oid));
        
        if (!"CREATED".equals(o.getStatus())) {
            throw new RuntimeException("Cannot pay - order status invalid");
        }
        return o;
    }
    
    private Payment buildPaymentTransaction(PaymentRequest req, Order order) {
        Payment txn = new Payment();
        txn.setId(UUID.randomUUID().toString());
        txn.setOrderId(req.getOrderId());
        txn.setAmount(req.getAmount());
        txn.setStatus("PENDING");
        txn.setPaymentId("PAY-" + UUID.randomUUID().toString().substring(0, 10));
        txn.setCreatedAt(Instant.now());
        return txn;
    }
    
    private void triggerAsyncMockPaymentProcess(Payment txn) {
        processPaymentAsync(txn);
    }
    
    @Async
    private void processPaymentAsync(Payment txn) {
        try {
            Thread.sleep(3000);
            txn.setStatus("SUCCESS");
            paymentRepository.save(txn);
            orderService.updateOrderStatus(txn.getOrderId(), "PAID");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            txn.setStatus("FAILED");
            paymentRepository.save(txn);
            orderService.updateOrderStatus(txn.getOrderId(), "FAILED");
        }
    }
    
    public Payment getPaymentById(String txnId) {
        return paymentRepository.findById(txnId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
    
    public Payment getPaymentByOrderId(String oid) {
        Payment txn = paymentRepository.findByOrderId(oid);
        if (txn == null) {
            throw new RuntimeException("No payment for order: " + oid);
        }
        return txn;
    }
}
