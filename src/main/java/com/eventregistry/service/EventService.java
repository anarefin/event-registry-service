package com.eventregistry.service;

import com.eventregistry.dto.EventRequest;
import com.eventregistry.dto.EventResponse;
import com.eventregistry.entity.Event;
import com.eventregistry.entity.Project;
import com.eventregistry.repository.EventRepository;
import com.eventregistry.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {
    
    private final EventRepository eventRepository;
    private final ProjectRepository projectRepository;
    
    @Transactional
    public EventResponse registerEvent(UUID projectId, EventRequest request) {
        log.info("Registering event: {} for project ID: {}", request.getName(), projectId);
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found with ID: " + projectId));
        
        Event event = Event.builder()
                .project(project)
                .name(request.getName())
                .exchange(request.getExchange())
                .routingKey(request.getRoutingKey())
                .fanoutEnabled(request.getFanoutEnabled())
                .build();
        
        event = eventRepository.save(event);
        log.info("Event registered with ID: {}", event.getId());
        
        return mapToResponse(event);
    }
    
    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByProject(UUID projectId) {
        log.info("Fetching events for project ID: {}", projectId);
        return eventRepository.findByProjectId(projectId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public EventResponse getEvent(UUID eventId) {
        log.info("Fetching event with ID: {}", eventId);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with ID: " + eventId));
        return mapToResponse(event);
    }
    
    private EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .projectId(event.getProject().getId())
                .name(event.getName())
                .exchange(event.getExchange())
                .routingKey(event.getRoutingKey())
                .fanoutEnabled(event.getFanoutEnabled())
                .createdAt(event.getCreatedAt())
                .build();
    }
}

