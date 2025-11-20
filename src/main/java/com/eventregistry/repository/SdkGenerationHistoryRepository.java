package com.eventregistry.repository;

import com.eventregistry.entity.SdkGenerationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SdkGenerationHistoryRepository extends JpaRepository<SdkGenerationHistory, UUID> {
    List<SdkGenerationHistory> findByProjectId(UUID projectId);
    Optional<SdkGenerationHistory> findByMavenCoordinates(String mavenCoordinates);
    List<SdkGenerationHistory> findByProjectIdOrderByGeneratedAtDesc(UUID projectId);
}

