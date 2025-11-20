package com.eventregistry.service;

import com.eventregistry.dto.ProjectRequest;
import com.eventregistry.dto.ProjectResponse;
import com.eventregistry.entity.Project;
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
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        log.info("Creating project: {}", request.getName());
        
        Project project = Project.builder()
                .name(request.getName())
                .groupId(request.getGroupId())
                .description(request.getDescription())
                .build();
        
        project = projectRepository.save(project);
        log.info("Project created with ID: {}", project.getId());
        
        return mapToResponse(project);
    }
    
    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID id) {
        log.info("Fetching project with ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with ID: " + id));
        return mapToResponse(project);
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        log.info("Fetching all projects");
        return projectRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private ProjectResponse mapToResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .groupId(project.getGroupId())
                .description(project.getDescription())
                .createdAt(project.getCreatedAt())
                .build();
    }
}

