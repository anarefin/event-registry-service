package com.example.clientdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for stock updates
 * Maps to inventory.stock.updated event schema
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateRequest {
    private String productId;
    private String sku;
    private String warehouseId;
    private Integer previousQuantity;
    private Integer currentQuantity;
    private String changeReason; // SALE, RESTOCK, RETURN, ADJUSTMENT, DAMAGED, TRANSFER
    private String updatedBy;
    private String orderId;
}

