package com.example.inclassassignment.controller;

import com.example.inclassassignment.dto.AddToCartRequest;
import com.example.inclassassignment.dto.CartItemResponse;
import com.example.inclassassignment.model.CartItem;
import com.example.inclassassignment.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {
    
    private final CartService cartService;
    
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    
    @PostMapping("/add")
    public ResponseEntity<?> insertItemToCart(@RequestBody AddToCartRequest req) {
        try {
            CartItem result = cartService.addToCart(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException err) {
            return ResponseEntity.badRequest().body(err.getMessage());
        }
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItemResponse>> retrieveCart(@PathVariable String userId) {
        try {
            List<CartItemResponse> items = cartService.getCartByUserId(userId);
            return ResponseEntity.ok(items);
        } catch (Exception err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<?> emptyCart(@PathVariable String userId) {
        try {
            cartService.clearCart(userId);
            Map<String, String> resp = new HashMap<>();
            resp.put("status", "Cart emptied successfully");
            return ResponseEntity.ok(resp);
        } catch (Exception err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
