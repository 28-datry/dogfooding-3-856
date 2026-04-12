package com.example.service;

import com.example.entity.Product;
import com.example.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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
        testProduct.setStockQuantity(100);
    }

    @Test
    void testCreateProduct() {
        Product createdProduct = productService.createProduct(testProduct);

        assertNotNull(createdProduct.getId());
        assertEquals("Test Product", createdProduct.getName());
        assertEquals("Test Description", createdProduct.getDescription());
        assertEquals(new BigDecimal("99.99"), createdProduct.getPrice());
        assertEquals(100, createdProduct.getStockQuantity());
        assertNotNull(createdProduct.getCreatedAt());
        assertNotNull(createdProduct.getUpdatedAt());
    }

    @Test
    void testGetProductById() {
        Product savedProduct = productRepository.save(testProduct);

        Optional<Product> foundProduct = productService.getProductById(savedProduct.getId());

        assertTrue(foundProduct.isPresent());
        assertEquals(savedProduct.getId(), foundProduct.get().getId());
        assertEquals("Test Product", foundProduct.get().getName());
    }

    @Test
    void testGetProductById_NotFound() {
        Optional<Product> foundProduct = productService.getProductById(999L);
        assertFalse(foundProduct.isPresent());
    }

    @Test
    void testGetAllProducts() {
        productRepository.save(testProduct);

        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setPrice(new BigDecimal("49.99"));
        product2.setStockQuantity(50);
        productRepository.save(product2);

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
    }

    @Test
    void testUpdateProduct() {
        Product savedProduct = productRepository.save(testProduct);

        Product updateDetails = new Product();
        updateDetails.setName("Updated Product");
        updateDetails.setDescription("Updated Description");
        updateDetails.setPrice(new BigDecimal("149.99"));
        updateDetails.setStockQuantity(200);

        Product updatedProduct = productService.updateProduct(savedProduct.getId(), updateDetails);

        assertEquals("Updated Product", updatedProduct.getName());
        assertEquals("Updated Description", updatedProduct.getDescription());
        assertEquals(new BigDecimal("149.99"), updatedProduct.getPrice());
        assertEquals(200, updatedProduct.getStockQuantity());
    }

    @Test
    void testUpdateProduct_NotFound() {
        Product updateDetails = new Product();
        updateDetails.setName("Updated Product");
        updateDetails.setPrice(new BigDecimal("149.99"));

        assertThrows(RuntimeException.class, () -> {
            productService.updateProduct(999L, updateDetails);
        });
    }

    @Test
    void testDeleteProduct() {
        Product savedProduct = productRepository.save(testProduct);
        Long productId = savedProduct.getId();

        productService.deleteProduct(productId);

        Optional<Product> deletedProduct = productRepository.findById(productId);
        assertFalse(deletedProduct.isPresent());
    }

    @Test
    void testExistsById() {
        Product savedProduct = productRepository.save(testProduct);

        assertTrue(productService.existsById(savedProduct.getId()));
        assertFalse(productService.existsById(999L));
    }
}
