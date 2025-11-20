package com.eventregistry.controller;

import com.eventregistry.dto.SdkGenerationRequest;
import com.eventregistry.dto.SdkGenerationResponse;
import com.eventregistry.service.SdkGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "SDK Generation", description = "SDK generation and management APIs")
public class SdkGeneratorController {
    
    private final SdkGenerationService sdkGenerationService;
    
    @PostMapping("/projects/{projectId}/generate-sdk")
    @Operation(summary = "Generate SDK", description = "Generate Producer or Consumer SDK for a project")
    @ApiResponse(responseCode = "201", description = "SDK generation started successfully")
    public ResponseEntity<SdkGenerationResponse> generateSdk(
            @PathVariable UUID projectId,
            @Valid @RequestBody SdkGenerationRequest request) {
        SdkGenerationResponse response = sdkGenerationService.generateSdk(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/projects/{projectId}/sdks")
    @Operation(summary = "Get project SDKs", description = "Retrieve all generated SDKs for a project")
    @ApiResponse(responseCode = "200", description = "SDKs retrieved successfully")
    public ResponseEntity<List<SdkGenerationResponse>> getSdksByProject(@PathVariable UUID projectId) {
        List<SdkGenerationResponse> response = sdkGenerationService.getSdksByProject(projectId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/sdks/{id}/info")
    @Operation(summary = "Get SDK info", description = "Retrieve SDK details including Maven coordinates")
    @ApiResponse(responseCode = "200", description = "SDK info retrieved successfully")
    @ApiResponse(responseCode = "404", description = "SDK not found")
    public ResponseEntity<SdkGenerationResponse> getSdkInfo(@PathVariable UUID id) {
        SdkGenerationResponse response = sdkGenerationService.getSdkInfo(id);
        return ResponseEntity.ok(response);
    }
}

