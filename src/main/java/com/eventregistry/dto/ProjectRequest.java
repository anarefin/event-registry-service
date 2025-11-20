package com.eventregistry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new project")
public class ProjectRequest {
    
    @NotBlank(message = "Project name is required")
    @Schema(description = "Name of the project", example = "payment-service")
    private String name;
    
    @NotBlank(message = "Group ID is required")
    @Schema(description = "Maven group ID for generated SDKs", example = "com.mycompany.events")
    private String groupId;
    
    @Schema(description = "Project description", example = "Payment processing events")
    private String description;
}

