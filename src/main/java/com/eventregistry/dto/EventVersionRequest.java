package com.eventregistry.dto;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to add a new event version with schema")
public class EventVersionRequest {
    
    @NotBlank(message = "Version is required")
    @Schema(description = "Semantic version", example = "1.0.0")
    private String version;
    
    @NotNull(message = "Schema is required")
    @Schema(description = "JSON Schema definition", example = "{\"type\":\"object\",\"properties\":{\"orderId\":{\"type\":\"string\"}}}")
    private JsonNode schema;
}

