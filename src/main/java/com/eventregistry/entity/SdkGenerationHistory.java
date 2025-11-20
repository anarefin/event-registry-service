package com.eventregistry.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sdk_generation_history",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_maven_coordinates", columnNames = "maven_coordinates")
    },
    indexes = {
        @Index(name = "idx_sdk_gen_project_id", columnList = "project_id"),
        @Index(name = "idx_sdk_gen_maven_coords", columnList = "maven_coordinates")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SdkGenerationHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sdk_type", nullable = false)
    private SdkType sdkType;
    
    @Column(nullable = false)
    private String version;
    
    @Column(name = "maven_coordinates")
    private String mavenCoordinates;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenerationStatus status;
    
    @Column(name = "sdk_path")
    private String sdkPath;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @CreationTimestamp
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;
    
    public enum SdkType {
        PRODUCER,
        CONSUMER
    }
    
    public enum GenerationStatus {
        IN_PROGRESS,
        SUCCESS,
        FAILED
    }
}

