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
@Schema(description = "Event version details response")
public class EventVersionResponse {
    
    @Schema(description = "Version unique identifier")
    private UUID id;
    
    @Schema(description = "Event ID")
    private UUID eventId;
    
    @Schema(description = "Version number")
    private String version;
    
    @Schema(description = "JSON Schema definition")
    private String schema;
    
    @Schema(description = "Version status")
    private String status;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
}

