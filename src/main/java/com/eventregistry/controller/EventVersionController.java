package com.eventregistry.controller;

import com.eventregistry.dto.EventVersionRequest;
import com.eventregistry.dto.EventVersionResponse;
import com.eventregistry.service.EventVersionService;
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
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Event Versions", description = "Event version management APIs")
public class EventVersionController {
    
    private final EventVersionService eventVersionService;
    
    @PostMapping("/{eventId}/versions")
    @Operation(summary = "Add event version", description = "Add a new version with JSON schema for an event")
    @ApiResponse(responseCode = "201", description = "Event version added successfully")
    public ResponseEntity<EventVersionResponse> addEventVersion(
            @PathVariable UUID eventId,
            @Valid @RequestBody EventVersionRequest request) {
        EventVersionResponse response = eventVersionService.addEventVersion(eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{eventId}/versions")
    @Operation(summary = "Get event versions", description = "Retrieve all versions for an event")
    @ApiResponse(responseCode = "200", description = "Event versions retrieved successfully")
    public ResponseEntity<List<EventVersionResponse>> getEventVersions(@PathVariable UUID eventId) {
        List<EventVersionResponse> response = eventVersionService.getEventVersions(eventId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{eventId}/versions/{version}")
    @Operation(summary = "Get specific event version", description = "Retrieve a specific version of an event")
    @ApiResponse(responseCode = "200", description = "Event version found")
    @ApiResponse(responseCode = "404", description = "Event version not found")
    public ResponseEntity<EventVersionResponse> getEventVersion(
            @PathVariable UUID eventId,
            @PathVariable String version) {
        EventVersionResponse response = eventVersionService.getEventVersion(eventId, version);
        return ResponseEntity.ok(response);
    }
}

