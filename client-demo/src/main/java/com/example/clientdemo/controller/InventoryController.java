package com.example.clientdemo.controller;

import com.example.clientdemo.dto.StockUpdateRequest;
import com.example.clientdemo.dto.StockUpdateResponse;
import com.example.clientdemo.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Inventory Management
 * Demonstrates Producer SDK integration for Inventory events
 * 
 * To use:
 * 1. Generate Inventory Management SDKs using Advanced-Events-Demo.postman_collection.json
 * 2. Update dependencies in build.gradle with inventory SDK coordinates
 * 3. Rebuild: ./gradlew clean build --refresh-dependencies
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Update stock levels and publish StockUpdated event
     * 
     * Example:
     * POST /api/inventory/stock
     * {
     *   "productId": "PROD-12345",
     *   "sku": "SKU-ABC-001",
     *   "warehouseId": "WH-CENTRAL",
     *   "previousQuantity": 150,
     *   "currentQuantity": 145,
     *   "changeReason": "SALE"
     * }
     */
    @PostMapping("/stock")
    public ResponseEntity<StockUpdateResponse> updateStock(@RequestBody StockUpdateRequest request) {
        log.info("Received stock update request for product: {}", request.getProductId());
        
        try {
            StockUpdateResponse response = inventoryService.updateStock(request);
            log.info("Stock updated successfully for product: {}", response.getProductId());
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            log.error("Failed to update stock", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(StockUpdateResponse.builder()
                            .message("Failed to update stock: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Inventory service is running");
    }
}

