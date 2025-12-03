package com.example.clientdemo.listener;

import com.example.ecommerce.ecommerceplatform.consumer.MessageListener;
import com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Event listener for OrderCreatedEvent
 * Demonstrates consumer SDK integration with auto-configuration
 * 
 * The SDK provides automatic configuration for RabbitMQ connection and queue management.
 * Simply implement MessageListener<T> and the framework handles the rest.
 * 
 * To use the latest SDK:
 * 1. Generate consumer SDK via Event Registry Service API
 * 2. Run 'gradle publishToMavenLocal' in generated SDK directory
 * 3. Update Maven coordinates in build.gradle
 * 4. Implement MessageListener<OrderCreatedEvent>
 */
@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {

    /**
     * Handle incoming OrderCreatedEvent
     * This method is automatically invoked when an event is received from RabbitMQ
     */
    @Override
    public void onMessage(OrderCreatedEvent event) {
        log.info("╔═══════════════════════════════════════════════════════════╗");
        log.info("║          ORDER CREATED EVENT RECEIVED                     ║");
        log.info("╚═══════════════════════════════════════════════════════════╝");
        
        // Log order details based on actual OrderCreated schema
        log.info("Order ID: {}", event.getOrderId());
        log.info("Customer ID: {}", event.getCustomerId());
        log.info("Order Date: {}", event.getOrderDate());
        log.info("Status: {}", event.getStatus());
        log.info("Total Amount: ${}", event.getTotalAmount());
        
        // Log order items
        if (event.getItems() != null && !event.getItems().isEmpty()) {
            log.info("Order Items ({} items):", event.getItems().size());
            event.getItems().forEach(item -> {
                log.info("  - Product: {}, Quantity: {}, Price: ${}", 
                    item.getProductId(), 
                    item.getQuantity(), 
                    item.getPrice());
            });
        }
        
        // Log shipping address
        if (event.getShippingAddress() != null) {
            var address = event.getShippingAddress();
            log.info("Shipping Address: {}, {}, {} {}, {}", 
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getZipCode(),
                address.getCountry());
        }
        
        log.info("─────────────────────────────────────────────────────────────");
        
        try {
            // Process the order with business logic
            processOrder(event);
            log.info("✓ Order processed successfully: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("✗ Failed to process order: {}", event.getOrderId(), e);
            // In production, you might want to:
            // - Send to dead letter queue
            // - Trigger compensation logic
            // - Alert monitoring system
            throw new RuntimeException("Order processing failed", e);
        }
    }

    /**
     * Business logic for order processing
     */
    private void processOrder(OrderCreatedEvent event) {
        log.info("▸ Validating inventory for order: {}", event.getOrderId());
        // TODO: Check inventory availability
        
        log.info("▸ Reserving stock for order: {}", event.getOrderId());
        // TODO: Reserve items from inventory
        
        log.info("▸ Calculating shipping for order: {}", event.getOrderId());
        // TODO: Calculate shipping costs based on address
        
        log.info("▸ Updating order status to CONFIRMED");
        // TODO: Update order status in database
        
        log.info("▸ Sending confirmation email to customer");
        // TODO: Trigger email notification
        
        log.info("✓ Order processing workflow completed for: {}", event.getOrderId());
    }
}

