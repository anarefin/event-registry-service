package com.example.clientdemo.service;

import com.example.clientdemo.dto.OrderRequest;
import com.example.clientdemo.dto.OrderResponse;
import com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent;
import com.example.ecommerce.ecommerceplatform.model.OrderItem;
import com.example.ecommerce.ecommerceplatform.model.ShippingAddress;
import com.example.ecommerce.ecommerceplatform.publisher.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for order business logic
 * Demonstrates producer SDK integration with auto-configuration
 * 
 * The SDK provides:
 * - Auto-configured RabbitMQ connection
 * - Type-safe event models
 * - Simple EventPublisher interface
 * - Automatic JSON serialization
 * 
 * To use the latest SDK:
 * 1. Generate producer SDK via Event Registry Service API with OrderCreated event
 * 2. Run 'gradle publishToMavenLocal' in generated SDK directory
 * 3. Update Maven coordinates in build.gradle
 * 4. Inject EventPublisher and use the generated model classes
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final EventPublisher eventPublisher;

    /**
     * Create an order and publish OrderCreatedEvent
     * This demonstrates the complete flow of using the producer SDK
     */
    public OrderResponse createOrder(OrderRequest request) {
        log.info("╔═══════════════════════════════════════════════════════════╗");
        log.info("║          CREATING ORDER                                   ║");
        log.info("╚═══════════════════════════════════════════════════════════╝");
        log.info("Customer ID: {}", request.getCustomerId());
        
        // 1. Generate order ID
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("Generated Order ID: {}", orderId);
        
        // 2. Calculate total amount
        double totalAmount = request.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        log.info("Total Amount: ${}", String.format("%.2f", totalAmount));
        
        // 3. Build order response
        OrderResponse response = OrderResponse.builder()
                .orderId(orderId)
                .customerId(request.getCustomerId())
                .status("PENDING")
                .totalAmount(totalAmount)
                .orderDate(OffsetDateTime.now().toLocalDateTime())
                .message("Order created successfully and event published")
                .build();
        
        // 4. Publish OrderCreatedEvent using the generated SDK
        log.info("─────────────────────────────────────────────────────────────");
        log.info("Publishing OrderCreatedEvent...");
        
        try {
            // Build the event using the SDK's generated model classes
            OrderCreatedEvent event = OrderCreatedEvent.builder()
                    .orderId(orderId)
                    .customerId(request.getCustomerId())
                    .orderDate(OffsetDateTime.now())
                    .status("PENDING")
                    .totalAmount(totalAmount)
                    .items(request.getItems().stream()
                            .map(item -> OrderItem.builder()
                                    .productId(item.getProductId())
                                    .quantity(item.getQuantity())
                                    .price(item.getPrice())
                                    .build())
                            .collect(Collectors.toList()))
                    .shippingAddress(ShippingAddress.builder()
                            .street(request.getShippingAddress().getStreet())
                            .city(request.getShippingAddress().getCity())
                            .state(request.getShippingAddress().getState())
                            .zipCode(request.getShippingAddress().getZipCode())
                            .country(request.getShippingAddress().getCountry())
                            .build())
                    .build();
            
            // Publish the event - SDK handles serialization and RabbitMQ communication
            eventPublisher.publish(event);
            
            log.info("✓ OrderCreatedEvent published successfully");
            log.info("  - Exchange: {} (from SDK configuration)", "ecommerce.orders");
            log.info("  - Routing Key: {} (from SDK configuration)", "order.created");
            log.info("  - Order ID: {}", orderId);
            
        } catch (Exception e) {
            log.error("✗ Failed to publish OrderCreatedEvent for order: {}", orderId, e);
            
            // In production, you might implement:
            // - Transactional outbox pattern (save event to DB, process later)
            // - Retry with exponential backoff
            // - Circuit breaker to prevent cascading failures
            // - Alert monitoring system
            
            throw new RuntimeException("Failed to publish order event - order rollback may be required", e);
        }
        
        log.info("╚═══════════════════════════════════════════════════════════╝");
        return response;
    }
}

