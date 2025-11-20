package com.eventregistry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to generate SDK")
public class SdkGenerationRequest {
    
    @NotBlank(message = "SDK type is required")
    @Pattern(regexp = "(?i)producer|consumer", message = "SDK type must be 'producer' or 'consumer' (case-insensitive)")
    @Schema(description = "Type of SDK to generate", example = "producer", allowableValues = {"producer", "consumer", "PRODUCER", "CONSUMER"})
    private String sdkType;
    
    @NotBlank(message = "Version is required")
    @Schema(description = "SDK version", example = "1.0.0")
    private String version;
}

