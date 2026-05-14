package com.instabuy.inventory.service;

import com.instabuy.inventory.entity.Inventory;
import com.instabuy.inventory.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    public Inventory createInventory(Inventory inventory) {
        inventory.setStatus(inventory.getQuantityAvailable() > 0 ? "IN_STOCK" : "OUT_OF_STOCK");
        inventory.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    public Optional<Inventory> getInventoryById(Long id) {
        return inventoryRepository.findById(id);
    }

    public Optional<Inventory> getInventoryByProductId(String productId) {
        return inventoryRepository.findByProductId(productId);
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @Transactional
    public Inventory updateInventoryStock(String productId, int quantityAvailable) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for productId: " + productId));
        inventory.setQuantityAvailable(quantityAvailable);
        inventory.setStatus(quantityAvailable > 0 ? "IN_STOCK" : "OUT_OF_STOCK");
        inventory.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public Inventory reserveInventory(String productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for productId: " + productId));
        if (inventory.getQuantityAvailable() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for productId: " + productId);
        }
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        inventory.setStatus(inventory.getQuantityAvailable() > 0 ? "IN_STOCK" : "OUT_OF_STOCK");
        inventory.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }
}