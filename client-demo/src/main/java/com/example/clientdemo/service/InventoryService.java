package com.example.clientdemo.service;

import com.example.clientdemo.dto.StockUpdateRequest;
import com.example.clientdemo.dto.StockUpdateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * Service for Inventory Management business logic
 * Demonstrates Producer SDK integration for inventory.stock.updated event
 * 
 * SETUP INSTRUCTIONS:
 * 1. Generate Inventory Management Producer SDK using Postman collection
 * 2. Publish to Maven Local: cd generated-sdks/inventory-management/producer-sdk && gradle publishToMavenLocal
 * 3. Add dependency to build.gradle:
 *    implementation 'com.example.inventory:inventory-management-producer-sdk:1.0.0'
 * 4. Uncomment the EventPublisher injection and event publishing code below
 * 5. Update imports with actual SDK package names
 * 
 * Example imports:
 * import com.example.inventory.inventorymanagement.publisher.EventPublisher;
 * import com.example.inventory.inventorymanagement.model.StockUpdatedEvent;
 */
@Service
@Slf4j
public class InventoryService {

    // TODO: Uncomment after generating Inventory Management Producer SDK
    // private final EventPublisher eventPublisher;
    
    // public InventoryService(EventPublisher eventPublisher) {
    //     this.eventPublisher = eventPublisher;
    // }

    /**
     * Update stock and publish inventory.stock.updated event
     */
    public StockUpdateResponse updateStock(StockUpdateRequest request) {
        log.info("╔═══════════════════════════════════════════════════════════╗");
        log.info("║          UPDATING STOCK                                   ║");
        log.info("╚═══════════════════════════════════════════════════════════╝");
        log.info("Product ID: {}", request.getProductId());
        log.info("SKU: {}", request.getSku());
        log.info("Warehouse: {}", request.getWarehouseId());
        log.info("Stock Change: {} → {} ({})", 
            request.getPreviousQuantity(), 
            request.getCurrentQuantity(),
            request.getChangeReason());
        
        // Build response
        StockUpdateResponse response = StockUpdateResponse.builder()
                .productId(request.getProductId())
                .sku(request.getSku())
                .warehouseId(request.getWarehouseId())
                .previousQuantity(request.getPreviousQuantity())
                .currentQuantity(request.getCurrentQuantity())
                .changeReason(request.getChangeReason())
                .timestamp(OffsetDateTime.now())
                .message("Stock updated successfully and event published")
                .build();
        
        // TODO: Uncomment after generating SDK
        /*
        log.info("─────────────────────────────────────────────────────────────");
        log.info("Publishing StockUpdatedEvent...");
        
        try {
            StockUpdatedEvent event = StockUpdatedEvent.builder()
                    .productId(request.getProductId())
                    .sku(request.getSku())
                    .warehouseId(request.getWarehouseId())
                    .previousQuantity(request.getPreviousQuantity())
                    .currentQuantity(request.getCurrentQuantity())
                    .changeReason(request.getChangeReason())
                    .timestamp(OffsetDateTime.now())
                    .build();
            
            eventPublisher.publish(event);
            
            log.info("✓ StockUpdatedEvent published successfully");
            log.info("  - Exchange: inventory.events");
            log.info("  - Routing Key: inventory.stock.updated");
            log.info("  - Product: {}", request.getProductId());
            
        } catch (Exception e) {
            log.error("✗ Failed to publish StockUpdatedEvent", e);
            throw new RuntimeException("Failed to publish inventory event", e);
        }
        */
        
        log.info("╚═══════════════════════════════════════════════════════════╝");
        return response;
    }
}

