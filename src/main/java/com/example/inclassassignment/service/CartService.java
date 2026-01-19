package com.example.inclassassignment.service;

import com.example.inclassassignment.dto.AddToCartRequest;
import com.example.inclassassignment.dto.CartItemResponse;
import com.example.inclassassignment.model.CartItem;
import com.example.inclassassignment.model.Product;
import com.example.inclassassignment.repository.CartRepository;
import com.example.inclassassignment.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CartService {
    
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    
    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }
    
    public CartItem addToCart(AddToCartRequest request) {
        validateProductExists(request.getProductId());
        CartItem entry = locateOrInitializeCartItem(request);
        return persistUpdatedCartItem(entry, request.getQuantity());
    }
    
    private void validateProductExists(String id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Item unavailable: " + id);
        }
    }
    
    private CartItem locateOrInitializeCartItem(AddToCartRequest req) {
        CartItem existing = cartRepository.findByUserIdAndProductId(req.getUserId(), req.getProductId());
        return existing != null ? existing : createNewItem(req);
    }
    
    private CartItem createNewItem(AddToCartRequest req) {
        CartItem item = new CartItem();
        item.setId(UUID.randomUUID().toString());
        item.setUserId(req.getUserId());
        item.setProductId(req.getProductId());
        item.setQuantity(req.getQuantity());
        return item;
    }
    
    private CartItem persistUpdatedCartItem(CartItem item, int qty) {
        item.setQuantity(item.getQuantity() + qty);
        return cartRepository.save(item);
    }
    
    public List<CartItemResponse> getCartByUserId(String userId) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        return items.stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    
    private CartItemResponse mapToResponse(CartItem ci) {
        Optional<Product> prod = productRepository.findById(ci.getProductId());
        CartItemResponse resp = new CartItemResponse();
        resp.setId(ci.getId());
        resp.setUserId(ci.getUserId());
        resp.setProductId(ci.getProductId());
        resp.setQuantity(ci.getQuantity());
        
        if (prod.isPresent()) {
            Product p = prod.get();
            resp.setProduct(new com.example.inclassassignment.dto.ProductResponse(
                p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getStock()
            ));
        }
        
        return resp;
    }
    
    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
    
    public List<CartItem> getCartItems(String userId) {
        return cartRepository.findByUserId(userId);
    }
}
