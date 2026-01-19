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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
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
        
        // Create order
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order.setItems(orderItems);
        
        // Set order ID for order items
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // Update product stock
        for (CartItem cartItem : cartItems) {
            Optional<Product> product = productRepository.findById(cartItem.getProductId());
            if (product.isPresent()) {
                Product p = product.get();
                p.setStock(p.getStock() - cartItem.getQuantity());
                productRepository.save(p);
            }
        }
        
        // Clear cart
        cartRepository.deleteByUserId(userId);
        
        return savedOrder;
    }
    
    public OrderResponse getOrderById(String orderId) {
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isEmpty()) {
            throw new RuntimeException("Order not found");
        }
        
        return convertToResponse(order.get());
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
        
        // Convert order items
        List<OrderItemResponse> itemResponses = order.getItems().stream()
            .map(item -> new OrderItemResponse(item.getProductId(), item.getQuantity(), item.getPrice()))
            .collect(Collectors.toList());
        response.setItems(itemResponses);
        
        // Get payment info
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
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isPresent()) {
            Order o = order.get();
            o.setStatus(status);
            orderRepository.save(o);
        }
    }
}
