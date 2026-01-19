package com.example.inclassassignment.service;

import com.example.inclassassignment.model.OrderItem;
import java.util.List;

public class OrderContext {
    private double total;
    private List<OrderItem> items;
    
    public OrderContext() {}
    
    public OrderContext(double total, List<OrderItem> items) {
        this.total = total;
        this.items = items;
    }
    
    public double getTotal() {
        return total;
    }
    
    public void setTotal(double total) {
        this.total = total;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
