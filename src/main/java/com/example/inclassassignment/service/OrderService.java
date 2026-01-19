package com.example.inclassassignment.service;

import com.example.inclassassignment.dto.CreateOrderRequest;
import com.example.inclassassignment.dto.OrderItemResponse;
import com.example.inclassassignment.dto.OrderResponse;
import com.example.inclassassignment.dto.PaymentResponse;
import com.example.inclassassignment.model.CartItem;
import com.example.inclassassignment.model.Order;
import com.example.inclassassignment.model.OrderItem;
import com.example.inclassassignment.model.Payment;
import com.example.inclassassignment.model.Product;
import com.example.inclassassignment.repository.CartRepository;
import com.example.inclassassignment.repository.OrderRepository;
import com.example.inclassassignment.repository.PaymentRepository;
import com.example.inclassassignment.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    
    public OrderService(OrderRepository orderRepository, CartRepository cartRepository, 
                       ProductRepository productRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
    }
    
    public Order createOrder(CreateOrderRequest request) {
        String accountId = request.getUserId();
        List<CartItem> items = cartRepository.findByUserId(accountId);
        
        if (items.isEmpty()) {
            throw new RuntimeException("Order failed - no items in cart");
        }
        
        OrderContext context = compileOrderDetails(items);
        Order purchase = assembleOrder(accountId, context);
        reduceProductStock(items);
        
        Order stored = orderRepository.save(purchase);
        cartRepository.deleteAll(items);
        return stored;
    }
    
    private OrderContext compileOrderDetails(List<CartItem> items) {
        OrderContext info = new OrderContext();
        double sum = 0;
        List<OrderItem> entries = new java.util.ArrayList<>();
        
        for (CartItem ci : items) {
            Product prod = productRepository.findById(ci.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product missing: " + ci.getProductId()));
            
            if (prod.getStock() < ci.getQuantity()) {
                throw new RuntimeException("Out of stock: " + prod.getName());
            }
            
            sum += prod.getPrice() * ci.getQuantity();
            entries.add(buildOrderEntry(ci, prod));
        }
        
        info.setTotal(sum);
        info.setItems(entries);
        return info;
    }
    
    private OrderItem buildOrderEntry(CartItem ci, Product prod) {
        OrderItem oi = new OrderItem();
        oi.setId(UUID.randomUUID().toString());
        oi.setProductId(ci.getProductId());
        oi.setQuantity(ci.getQuantity());
        oi.setPrice(prod.getPrice());
        return oi;
    }
    
    private Order assembleOrder(String accountId, OrderContext context) {
        Order o = new Order();
        o.setId(UUID.randomUUID().toString());
        o.setUserId(accountId);
        o.setTotalAmount(context.getTotal());
        o.setStatus("CREATED");
        o.setCreatedAt(Instant.now());
        o.setItems(context.getItems());
        return o;
    }
    
    private void reduceProductStock(List<CartItem> items) {
        for (CartItem ci : items) {
            Product p = productRepository.findById(ci.getProductId()).get();
            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);
        }
    }
    
    public OrderResponse getOrderById(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToResponse(order);
    }
    
    public List<OrderResponse> getOrdersByUserId(String userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream().map(this::convertToResponse).collect(Collectors.toList());
    }
    
    private OrderResponse convertToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        
        List<OrderItemResponse> itemResponses = order.getItems().stream()
            .map(item -> new OrderItemResponse(item.getProductId(), item.getQuantity(), item.getPrice()))
            .collect(Collectors.toList());
        response.setItems(itemResponses);
        
        Payment payment = paymentRepository.findByOrderId(order.getId());
        if (payment != null) {
            PaymentResponse paymentResponse = new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getPaymentId()
            );
            response.setPayment(paymentResponse);
        }
        
        return response;
    }
    
    public void updateOrderStatus(String orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        orderRepository.save(order);
    }
}
