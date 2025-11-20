package com.eventregistry.service;

import com.eventregistry.dto.SdkGenerationRequest;
import com.eventregistry.dto.SdkGenerationResponse;
import com.eventregistry.entity.SdkGenerationHistory;
import com.eventregistry.generator.SdkGeneratorService;
import com.eventregistry.repository.SdkGenerationHistoryRepository;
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
public class SdkGenerationService {
    
    private final SdkGeneratorService sdkGeneratorService;
    private final SdkGenerationHistoryRepository sdkGenerationHistoryRepository;
    
    public SdkGenerationResponse generateSdk(UUID projectId, SdkGenerationRequest request) {
        log.info("Generating SDK for project: {}, type: {}", projectId, request.getSdkType());
        
        UUID historyId = sdkGeneratorService.generateSdk(projectId, request.getSdkType(), request.getVersion());
        
        SdkGenerationHistory history = sdkGenerationHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("Generation history not found"));
        
        return mapToResponse(history);
    }
    
    @Transactional(readOnly = true)
    public List<SdkGenerationResponse> getSdksByProject(UUID projectId) {
        log.info("Fetching SDKs for project: {}", projectId);
        return sdkGenerationHistoryRepository.findByProjectIdOrderByGeneratedAtDesc(projectId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public SdkGenerationResponse getSdkInfo(UUID sdkId) {
        log.info("Fetching SDK info: {}", sdkId);
        SdkGenerationHistory history = sdkGenerationHistoryRepository.findById(sdkId)
                .orElseThrow(() -> new RuntimeException("SDK not found: " + sdkId));
        return mapToResponse(history);
    }
    
    private SdkGenerationResponse mapToResponse(SdkGenerationHistory history) {
        return SdkGenerationResponse.builder()
                .id(history.getId())
                .projectId(history.getProject().getId())
                .sdkType(history.getSdkType().name())
                .version(history.getVersion())
                .mavenCoordinates(history.getMavenCoordinates())
                .status(history.getStatus().name())
                .sdkPath(history.getSdkPath())
                .errorMessage(history.getErrorMessage())
                .generatedAt(history.getGeneratedAt())
                .build();
    }
}

