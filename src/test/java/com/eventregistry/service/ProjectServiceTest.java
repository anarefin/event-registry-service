package com.eventregistry.service;

import com.eventregistry.dto.ProjectRequest;
import com.eventregistry.dto.ProjectResponse;
import com.eventregistry.entity.Project;
import com.eventregistry.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    
    @Mock
    private ProjectRepository projectRepository;
    
    @InjectMocks
    private ProjectService projectService;
    
    private Project testProject;
    private UUID projectId;
    
    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        testProject = Project.builder()
                .id(projectId)
                .name("test-project")
                .groupId("com.test.events")
                .description("Test project")
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void testCreateProject() {
        ProjectRequest request = ProjectRequest.builder()
                .name("test-project")
                .groupId("com.test.events")
                .description("Test project")
                .build();
        
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);
        
        ProjectResponse response = projectService.createProject(request);
        
        assertNotNull(response);
        assertEquals("test-project", response.getName());
        assertEquals("com.test.events", response.getGroupId());
        verify(projectRepository, times(1)).save(any(Project.class));
    }
    
    @Test
    void testGetProject() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
        
        ProjectResponse response = projectService.getProject(projectId);
        
        assertNotNull(response);
        assertEquals(projectId, response.getId());
        assertEquals("test-project", response.getName());
    }
    
    @Test
    void testGetProjectNotFound() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> projectService.getProject(projectId));
    }
    
    @Test
    void testGetAllProjects() {
        Project project2 = Project.builder()
                .id(UUID.randomUUID())
                .name("another-project")
                .groupId("com.test.events")
                .build();
        
        when(projectRepository.findAll()).thenReturn(Arrays.asList(testProject, project2));
        
        List<ProjectResponse> responses = projectService.getAllProjects();
        
        assertNotNull(responses);
        assertEquals(2, responses.size());
    }
}

