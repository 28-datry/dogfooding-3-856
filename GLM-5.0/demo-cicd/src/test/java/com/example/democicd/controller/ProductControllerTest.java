package com.example.democicd.controller;

import com.example.democicd.entity.Product;
import com.example.democicd.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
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
    @DisplayName("POST /api/products - Should create product")
    void testCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Test Product")))
                .andExpect(jsonPath("$.description", is("Test Description")))
                .andExpect(jsonPath("$.price", is(99.99)))
                .andExpect(jsonPath("$.quantity", is(100)));
    }
    
    @Test
    @DisplayName("GET /api/products/{id} - Should get product by id")
    void testGetProductById() throws Exception {
        Product saved = productRepository.save(testProduct);
        
        mockMvc.perform(get("/api/products/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Test Product")));
    }
    
    @Test
    @DisplayName("GET /api/products/{id} - Should return 404 for non-existent product")
    void testGetProductByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("GET /api/products - Should get all products")
    void testGetAllProducts() throws Exception {
        productRepository.save(testProduct);
        
        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setPrice(new BigDecimal("49.99"));
        product2.setQuantity(50);
        productRepository.save(product2);
        
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Test Product")))
                .andExpect(jsonPath("$[1].name", is("Product 2")));
    }
    
    @Test
    @DisplayName("GET /api/products - Should return empty list")
    void testGetAllProductsEmpty() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
    
    @Test
    @DisplayName("PUT /api/products/{id} - Should update product")
    void testUpdateProduct() throws Exception {
        Product saved = productRepository.save(testProduct);
        
        Product updateData = new Product();
        updateData.setName("Updated Product");
        updateData.setDescription("Updated Description");
        updateData.setPrice(new BigDecimal("149.99"));
        updateData.setQuantity(200);
        
        mockMvc.perform(put("/api/products/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Product")))
                .andExpect(jsonPath("$.description", is("Updated Description")))
                .andExpect(jsonPath("$.price", is(149.99)))
                .andExpect(jsonPath("$.quantity", is(200)));
    }
    
    @Test
    @DisplayName("PUT /api/products/{id} - Should return 404 for non-existent product")
    void testUpdateProductNotFound() throws Exception {
        Product updateData = new Product();
        updateData.setName("Updated");
        updateData.setPrice(BigDecimal.ONE);
        updateData.setQuantity(1);
        
        mockMvc.perform(put("/api/products/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("DELETE /api/products/{id} - Should delete product")
    void testDeleteProduct() throws Exception {
        Product saved = productRepository.save(testProduct);
        
        mockMvc.perform(delete("/api/products/{id}", saved.getId()))
                .andExpect(status().isNoContent());
    }
    
    @Test
    @DisplayName("DELETE /api/products/{id} - Should return 404 for non-existent product")
    void testDeleteProductNotFound() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
