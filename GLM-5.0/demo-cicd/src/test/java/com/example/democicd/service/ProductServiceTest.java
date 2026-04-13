package com.example.democicd.service;

import com.example.democicd.entity.Product;
import com.example.democicd.repository.ProductRepository;
import com.example.democicd.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductServiceTest {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductRepository productRepository;
    
    private Product testProduct;
    
    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        
        testProduct = new Product();
        testProduct.setName("Test Product");
        testProduct.setDescription("Test Description");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setQuantity(100);
    }
    
    @Test
    @DisplayName("Should create product successfully")
    void testCreate() {
        Product created = productService.create(testProduct);
        
        assertNotNull(created.getId());
        assertEquals("Test Product", created.getName());
        assertEquals("Test Description", created.getDescription());
        assertEquals(new BigDecimal("99.99"), created.getPrice());
        assertEquals(100, created.getQuantity());
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Should get product by id successfully")
    void testGetById() {
        Product created = productService.create(testProduct);
        
        Product found = productService.getById(created.getId());
        
        assertNotNull(found);
        assertEquals(created.getId(), found.getId());
        assertEquals("Test Product", found.getName());
    }
    
    @Test
    @DisplayName("Should throw exception when product not found")
    void testGetByIdNotFound() {
        assertThrows(RuntimeException.class, () -> productService.getById(999L));
    }
    
    @Test
    @DisplayName("Should get all products successfully")
    void testGetAll() {
        productService.create(testProduct);
        
        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setDescription("Description 2");
        product2.setPrice(new BigDecimal("49.99"));
        product2.setQuantity(50);
        productService.create(product2);
        
        List<Product> products = productService.getAll();
        
        assertEquals(2, products.size());
    }
    
    @Test
    @DisplayName("Should return empty list when no products")
    void testGetAllEmpty() {
        List<Product> products = productService.getAll();
        assertTrue(products.isEmpty());
    }
    
    @Test
    @DisplayName("Should update product successfully")
    void testUpdate() {
        Product created = productService.create(testProduct);
        
        Product updateData = new Product();
        updateData.setName("Updated Product");
        updateData.setDescription("Updated Description");
        updateData.setPrice(new BigDecimal("149.99"));
        updateData.setQuantity(200);
        
        Product updated = productService.update(created.getId(), updateData);
        
        assertEquals("Updated Product", updated.getName());
        assertEquals("Updated Description", updated.getDescription());
        assertEquals(new BigDecimal("149.99"), updated.getPrice());
        assertEquals(200, updated.getQuantity());
    }
    
    @Test
    @DisplayName("Should throw exception when updating non-existent product")
    void testUpdateNotFound() {
        Product updateData = new Product();
        updateData.setName("Updated");
        updateData.setPrice(BigDecimal.ONE);
        updateData.setQuantity(1);
        
        assertThrows(RuntimeException.class, () -> productService.update(999L, updateData));
    }
    
    @Test
    @DisplayName("Should delete product successfully")
    void testDelete() {
        Product created = productService.create(testProduct);
        Long id = created.getId();
        
        productService.delete(id);
        
        assertFalse(productRepository.findById(id).isPresent());
    }
    
    @Test
    @DisplayName("Should throw exception when deleting non-existent product")
    void testDeleteNotFound() {
        assertThrows(RuntimeException.class, () -> productService.delete(999L));
    }
}
