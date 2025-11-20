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
@Schema(description = "SDK generation details response")
public class SdkGenerationResponse {
    
    @Schema(description = "Generation history unique identifier")
    private UUID id;
    
    @Schema(description = "Project ID")
    private UUID projectId;
    
    @Schema(description = "SDK type")
    private String sdkType;
    
    @Schema(description = "SDK version")
    private String version;
    
    @Schema(description = "Maven coordinates (groupId:artifactId:version)")
    private String mavenCoordinates;
    
    @Schema(description = "Generation status")
    private String status;
    
    @Schema(description = "SDK directory path")
    private String sdkPath;
    
    @Schema(description = "Error message if generation failed")
    private String errorMessage;
    
    @Schema(description = "Generation timestamp")
    private LocalDateTime generatedAt;
}

