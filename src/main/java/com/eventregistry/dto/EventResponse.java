package com.eventregistry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Event details response")
public class EventResponse {
    
    @Schema(description = "Event unique identifier")
    private UUID id;
    
    @Schema(description = "Project ID")
    private UUID projectId;
    
    @Schema(description = "Event name")
    private String name;
    
    @Schema(description = "RabbitMQ exchange name")
    private String exchange;
    
    @Schema(description = "RabbitMQ routing key")
    private String routingKey;
    
    @Schema(description = "Whether fanout exchange is enabled")
    private Boolean fanoutEnabled;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
}

