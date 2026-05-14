package com.instabuy.inventory.controller;

import com.instabuy.common.dto.ApiResponse;
import com.instabuy.common.dto.InventoryRequest;
import com.instabuy.inventory.entity.Product;
import com.instabuy.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody Product product) {
        try {
            Product createdProduct = inventoryService.createProduct(product);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(201, "Product created successfully", createdProduct));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Error creating product: " + e.getMessage(), null));
        }
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<Product>> getProduct(@PathVariable Long productId) {
        try {
            Product product = inventoryService.getProduct(productId);
            return ResponseEntity.ok(new ApiResponse<>(200, "Product retrieved successfully", product));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "Product not found", null));
        }
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        try {
            List<Product> products = inventoryService.getAllProducts();
            return ResponseEntity.ok(new ApiResponse<>(200, "Products retrieved successfully", products));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Error retrieving products", null));
        }
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkAvailability(
            @RequestParam Long productId,
            @RequestParam int quantity) {
        try {
            boolean available = inventoryService.checkAvailability(productId, quantity);
            return ResponseEntity.ok(available);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<String>> reserveStock(@RequestBody InventoryRequest request) {
        try {
            inventoryService.reserveStock(request.getProductId(), request.getQuantity());
            return ResponseEntity.ok(new ApiResponse<>(200, "Stock reserved successfully", "Reserved"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Error reserving stock: " + e.getMessage(), null));
        }
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse<String>> releaseStock(@RequestBody InventoryRequest request) {
        try {
            inventoryService.releaseStock(request.getProductId(), request.getQuantity());
            return ResponseEntity.ok(new ApiResponse<>(200, "Stock released successfully", "Released"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Error releasing stock: " + e.getMessage(), null));
        }
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<String>> confirmStock(@RequestBody InventoryRequest request) {
        try {
            inventoryService.confirmStock(request.getProductId(), request.getQuantity());
            return ResponseEntity.ok(new ApiResponse<>(200, "Stock confirmed successfully", "Confirmed"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Error confirming stock: " + e.getMessage(), null));
        }
    }
}
