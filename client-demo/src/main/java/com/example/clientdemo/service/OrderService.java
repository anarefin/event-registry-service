package com.example.clientdemo.service;

import com.example.clientdemo.dto.OrderRequest;
import com.example.clientdemo.dto.OrderResponse;
import com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent;
import com.example.ecommerce.ecommerceplatform.publisher.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for order business logic
 * Demonstrates producer SDK integration for event publishing
 * 
 * Note: After generating the producer SDK, uncomment and update
 * the event publishing code with actual SDK classes.
 * 
 * Example:
 * import com.eventregistry.sdk.projectname.model.OrderCreatedEvent;
 * import com.eventregistry.sdk.projectname.publisher.EventPublisher;
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final EventPublisher eventPublisher;

    /**
     * Create an order and publish OrderCreatedEvent
     */
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());
        
        // Generate order ID
        String orderId = UUID.randomUUID().toString();
        
        // Calculate total amount
        double totalAmount = request.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        
        // Create order response
        OrderResponse response = OrderResponse.builder()
                .orderId(orderId)
                .customerId(request.getCustomerId())
                .status("PENDING")
                .totalAmount(totalAmount)
                .orderDate(LocalDateTime.now())
                .message("Order created successfully")
                .build();
        
        // Publish event using producer SDK
        // Note: The current SDK was generated with a user registration schema
        // For demonstration purposes, we'll map order data to the available fields
        try {
            OrderCreatedEvent event = OrderCreatedEvent.builder()
                    .userId(UUID.fromString(orderId))
                    .username(request.getCustomerId())
                    .email(request.getCustomerId() + "@example.com")
                    .registrationDate(LocalDateTime.now())
                    .preferences(List.of("order:status:" + "PENDING"))
                    .build();
            
            eventPublisher.publish(event);
            log.info("OrderCreatedEvent published for order: {}", orderId);
            log.warn("SDK was generated with user registration schema - order data was adapted to fit available fields");
            
        } catch (Exception e) {
            log.error("Failed to publish OrderCreatedEvent", e);
            // Depending on business requirements, you might want to:
            // 1. Rollback the order creation
            // 2. Store event for retry
            // 3. Continue without publishing (compensating action)
            throw new RuntimeException("Failed to publish order event", e);
        }
        
        return response;
    }
}

