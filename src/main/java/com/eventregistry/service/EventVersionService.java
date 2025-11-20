package com.eventregistry.service;

import com.eventregistry.dto.EventVersionRequest;
import com.eventregistry.dto.EventVersionResponse;
import com.eventregistry.entity.Event;
import com.eventregistry.entity.EventVersion;
import com.eventregistry.repository.EventRepository;
import com.eventregistry.repository.EventVersionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventVersionService {
    
    private final EventVersionRepository eventVersionRepository;
    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;
    
    @Transactional
    public EventVersionResponse addEventVersion(UUID eventId, EventVersionRequest request) {
        log.info("Adding event version: {} for event ID: {}", request.getVersion(), eventId);
        
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with ID: " + eventId));
        
        // Convert JsonNode to String
        String schemaJson;
        try {
            schemaJson = objectMapper.writeValueAsString(request.getSchema());
        } catch (Exception e) {
            log.error("Failed to convert schema to JSON string", e);
            throw new RuntimeException("Invalid schema format: " + e.getMessage());
        }
        
        // Validate JSON schema
        validateJsonSchema(schemaJson);
        
        // Check if version already exists
        eventVersionRepository.findByEventIdAndVersion(eventId, request.getVersion())
                .ifPresent(v -> {
                    throw new RuntimeException("Version " + request.getVersion() + " already exists for this event");
                });
        
        EventVersion eventVersion = EventVersion.builder()
                .event(event)
                .version(request.getVersion())
                .schema(schemaJson)
                .status(EventVersion.VersionStatus.ACTIVE)
                .build();
        
        eventVersion = eventVersionRepository.save(eventVersion);
        log.info("Event version added with ID: {}", eventVersion.getId());
        
        return mapToResponse(eventVersion);
    }
    
    @Transactional(readOnly = true)
    public List<EventVersionResponse> getEventVersions(UUID eventId) {
        log.info("Fetching versions for event ID: {}", eventId);
        return eventVersionRepository.findByEventIdOrderByCreatedAtDesc(eventId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public EventVersionResponse getEventVersion(UUID eventId, String version) {
        log.info("Fetching version: {} for event ID: {}", version, eventId);
        EventVersion eventVersion = eventVersionRepository.findByEventIdAndVersion(eventId, version)
                .orElseThrow(() -> new RuntimeException("Version not found: " + version));
        return mapToResponse(eventVersion);
    }
    
    private void validateJsonSchema(String schemaJson) {
        try {
            JsonNode schemaNode = objectMapper.readTree(schemaJson);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaNode);
            
            // Try to validate an empty object to ensure schema is well-formed
            JsonNode testNode = objectMapper.createObjectNode();
            Set<ValidationMessage> errors = schema.validate(testNode);
            
            log.info("JSON schema validation successful");
        } catch (Exception e) {
            log.error("Invalid JSON schema", e);
            throw new RuntimeException("Invalid JSON schema: " + e.getMessage());
        }
    }
    
    private EventVersionResponse mapToResponse(EventVersion eventVersion) {
        return EventVersionResponse.builder()
                .id(eventVersion.getId())
                .eventId(eventVersion.getEvent().getId())
                .version(eventVersion.getVersion())
                .schema(eventVersion.getSchema())
                .status(eventVersion.getStatus().name())
                .createdAt(eventVersion.getCreatedAt())
                .build();
    }
}

