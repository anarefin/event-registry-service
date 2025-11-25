package com.example.clientdemo.listener;

import com.example.ecommerce.ecommerceplatform.consumer.MessageListener;
import com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Event listener for OrderCreatedEvent
 * Demonstrates consumer SDK integration
 * 
 * Note: After generating the consumer SDK, uncomment and update
 * the imports and implementation with actual SDK classes.
 * 
 * Example imports:
 * import com.eventregistry.sdk.projectname.model.OrderCreatedEvent;
 * import com.eventregistry.sdk.projectname.consumer.MessageListener;
 */
@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {

    /**
     * Handle incoming OrderCreatedEvent
     * Note: The current SDK was generated with a user registration schema
     * For demonstration purposes, we're receiving events with user registration fields
     */
    @Override
    public void onMessage(OrderCreatedEvent event) {
        log.info("=== Received OrderCreatedEvent ===");
        log.info("User ID (Order ID): {}", event.getUserId());
        log.info("Username (Customer ID): {}", event.getUsername());
        log.info("Email: {}", event.getEmail());
        log.info("Registration Date (Order Date): {}", event.getRegistrationDate());
        
        if (event.getPreferences() != null && !event.getPreferences().isEmpty()) {
            log.info("Preferences:");
            event.getPreferences().forEach(pref -> {
                log.info("  - {}", pref);
            });
        }
        
        if (event.getProfile() != null && !event.getProfile().isEmpty()) {
            log.info("Profile (Additional Data):");
            event.getProfile().forEach((key, value) -> {
                log.info("  - {}: {}", key, value);
            });
        }
        
        log.info("=== Processing Order ===");
        
        try {
            // Simulate order processing
            processOrder(event);
            log.info("Order processed successfully: {}", event.getUserId());
        } catch (Exception e) {
            log.error("Failed to process order: {}", event.getUserId(), e);
            throw new RuntimeException("Order processing failed", e);
        }
    }

    /**
     * Process the order (business logic)
     */
    private void processOrder(OrderCreatedEvent event) {
        // Example processing steps:
        // 1. Validate inventory
        // 2. Reserve stock
        // 3. Calculate shipping
        // 4. Update order status
        // 5. Send confirmation email
        
        log.info("Validating inventory for order: {}", event.getUserId());
        log.info("Reserving stock for order: {}", event.getUserId());
        log.info("Calculating shipping for order: {}", event.getUserId());
        log.info("Order processing completed for: {}", event.getUserId());
        log.warn("SDK was generated with user registration schema - received data was interpreted as order information");
    }
}

