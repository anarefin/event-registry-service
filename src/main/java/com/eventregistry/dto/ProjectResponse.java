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
@Schema(description = "Project details response")
public class ProjectResponse {
    
    @Schema(description = "Project unique identifier")
    private UUID id;
    
    @Schema(description = "Project name")
    private String name;
    
    @Schema(description = "Maven group ID")
    private String groupId;
    
    @Schema(description = "Project description")
    private String description;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
}

