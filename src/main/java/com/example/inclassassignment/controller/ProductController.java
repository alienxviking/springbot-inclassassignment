package com.example.inclassassignment.controller;

import com.example.inclassassignment.model.Product;
import com.example.inclassassignment.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @PostMapping
    public ResponseEntity<?> registerNewProduct(@RequestBody Product item) {
        try {
            Product saved = productService.createProduct(item);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (RuntimeException err) {
            return ResponseEntity.badRequest().body(err.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Product>> retrieveAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable String id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Product>> lookupProducts(@RequestParam String q) {
        return ResponseEntity.ok(productService.searchProducts(q));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> editProduct(@PathVariable String id, @RequestBody Product data) {
        Product modified = productService.updateProduct(id, data);
        if (modified != null) {
            return ResponseEntity.ok(modified);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found");
    }
}
