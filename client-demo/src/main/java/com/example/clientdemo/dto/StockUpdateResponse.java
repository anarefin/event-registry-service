package com.example.clientdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Response DTO for stock updates
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateResponse {
    private String productId;
    private String sku;
    private String warehouseId;
    private Integer previousQuantity;
    private Integer currentQuantity;
    private String changeReason;
    private OffsetDateTime timestamp;
    private String message;
}

