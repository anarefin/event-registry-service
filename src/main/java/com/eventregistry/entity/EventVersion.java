package com.eventregistry.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "event_versions",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_version", columnNames = {"event_id", "version"})
    },
    indexes = {
        @Index(name = "idx_event_version_event_id", columnList = "event_id"),
        @Index(name = "idx_event_version_version", columnList = "version")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventVersion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    
    @Column(nullable = false)
    private String version;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String schema;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VersionStatus status = VersionStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum VersionStatus {
        ACTIVE,
        DEPRECATED,
        RETIRED
    }
}

