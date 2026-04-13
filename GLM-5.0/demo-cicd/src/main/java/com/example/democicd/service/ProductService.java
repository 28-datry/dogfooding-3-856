package com.example.democicd.service;

import com.example.democicd.entity.Product;
import java.util.List;

public interface ProductService {
    
    Product create(Product product);
    
    Product getById(Long id);
    
    List<Product> getAll();
    
    Product update(Long id, Product product);
    
    void delete(Long id);
}
