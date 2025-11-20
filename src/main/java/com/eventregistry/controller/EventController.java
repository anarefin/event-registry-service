package com.eventregistry.controller;

import com.eventregistry.dto.EventRequest;
import com.eventregistry.dto.EventResponse;
import com.eventregistry.service.EventService;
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
@Tag(name = "Events", description = "Event management APIs")
public class EventController {
    
    private final EventService eventService;
    
    @PostMapping("/projects/{projectId}/events")
    @Operation(summary = "Register a new event", description = "Register a new event under a project")
    @ApiResponse(responseCode = "201", description = "Event registered successfully")
    public ResponseEntity<EventResponse> registerEvent(
            @PathVariable UUID projectId,
            @Valid @RequestBody EventRequest request) {
        EventResponse response = eventService.registerEvent(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/projects/{projectId}/events")
    @Operation(summary = "Get events by project", description = "Retrieve all events for a project")
    @ApiResponse(responseCode = "200", description = "Events retrieved successfully")
    public ResponseEntity<List<EventResponse>> getEventsByProject(@PathVariable UUID projectId) {
        List<EventResponse> response = eventService.getEventsByProject(projectId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/events/{eventId}")
    @Operation(summary = "Get event by ID", description = "Retrieve event details by unique identifier")
    @ApiResponse(responseCode = "200", description = "Event found")
    @ApiResponse(responseCode = "404", description = "Event not found")
    public ResponseEntity<EventResponse> getEvent(@PathVariable UUID eventId) {
        EventResponse response = eventService.getEvent(eventId);
        return ResponseEntity.ok(response);
    }
}

