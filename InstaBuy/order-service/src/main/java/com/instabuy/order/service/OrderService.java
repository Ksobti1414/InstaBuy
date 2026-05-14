package com.instabuy.order.service;

import com.instabuy.common.constant.OrderStatus;
import com.instabuy.common.dto.OrderRequest;
import com.instabuy.common.exception.ResourceNotFoundException;
import com.instabuy.order.entity.Order;
import com.instabuy.order.entity.OrderItem;
import com.instabuy.order.repository.OrderRepository;
import com.instabuy.order.repository.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private RestTemplate restTemplate;

    @Transactional
    public Order createOrder(OrderRequest request) {
        // Check inventory availability
        boolean isAvailable = checkInventoryAvailability(request.getProductId(), request.getQuantity());
        
        if (!isAvailable) {
            throw new RuntimeException("Product not available in requested quantity");
        }

        // Create order
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setTotalAmount(request.getTotalAmount());
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);

        // Create order items
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(savedOrder.getId());
        orderItem.setProductId(request.getProductId());
        orderItem.setQuantity(request.getQuantity());
        orderItem.setPrice(request.getTotalAmount() / request.getQuantity());
        orderItem.calculateSubTotal();

        orderItemRepository.save(orderItem);

        // Reserve inventory
        reserveInventory(request.getProductId(), request.getQuantity());

        return savedOrder;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        
        // Release inventory
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        for (OrderItem item : items) {
            releaseInventory(item.getProductId(), item.getQuantity());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    private boolean checkInventoryAvailability(Long productId, int quantity) {
        try {
            String url = "http://localhost:8082/api/inventory/check-availability?productId=" + productId + "&quantity=" + quantity;
            Boolean response = restTemplate.getForObject(url, Boolean.class);
            return response != null && response;
        } catch (Exception e) {
            throw new RuntimeException("Error checking inventory: " + e.getMessage());
        }
    }

    private void reserveInventory(Long productId, int quantity) {
        try {
            String url = "http://localhost:8082/api/inventory/reserve";
            restTemplate.postForObject(url, new com.instabuy.common.dto.InventoryRequest(productId, quantity), Void.class);
        } catch (Exception e) {
            throw new RuntimeException("Error reserving inventory: " + e.getMessage());
        }
    }

    private void releaseInventory(Long productId, int quantity) {
        try {
            String url = "http://localhost:8082/api/inventory/release";
            restTemplate.postForObject(url, new com.instabuy.common.dto.InventoryRequest(productId, quantity), Void.class);
        } catch (Exception e) {
            throw new RuntimeException("Error releasing inventory: " + e.getMessage());
        }
    }
}
