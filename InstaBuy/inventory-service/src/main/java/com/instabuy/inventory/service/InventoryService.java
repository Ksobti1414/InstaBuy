package com.instabuy.inventory.service;

import com.instabuy.common.exception.InsufficientStockException;
import com.instabuy.common.exception.ResourceNotFoundException;
import com.instabuy.inventory.entity.Product;
import com.instabuy.inventory.entity.StockMovement;
import com.instabuy.inventory.repository.ProductRepository;
import com.instabuy.inventory.repository.StockMovementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class InventoryService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public boolean checkAvailability(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return product.getQuantityInStock() >= quantity;
    }

    @Transactional
    public void reserveStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        if (product.getQuantityInStock() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product: " + productId);
        }

        // Update stock
        product.setQuantityInStock(product.getQuantityInStock() - quantity);
        productRepository.save(product);

        // Record movement
        StockMovement movement = new StockMovement();
        movement.setProductId(productId);
        movement.setQuantityChanged(-quantity);
        movement.setMovementType("RESERVED");
        stockMovementRepository.save(movement);
    }

    @Transactional
    public void releaseStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        // Update stock
        product.setQuantityInStock(product.getQuantityInStock() + quantity);
        productRepository.save(product);

        // Record movement
        StockMovement movement = new StockMovement();
        movement.setProductId(productId);
        movement.setQuantityChanged(quantity);
        movement.setMovementType("RELEASED");
        stockMovementRepository.save(movement);
    }

    @Transactional
    public void confirmStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        // Stock is already deducted during reservation, just log confirmation
        StockMovement movement = new StockMovement();
        movement.setProductId(productId);
        movement.setQuantityChanged(-quantity);
        movement.setMovementType("CONFIRMED");
        stockMovementRepository.save(movement);
    }

    public Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<StockMovement> getStockMovements(Long productId) {
        return stockMovementRepository.findByProductId(productId);
    }
}
