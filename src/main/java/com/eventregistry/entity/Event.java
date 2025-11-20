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
@Table(name = "events",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_project_name", columnNames = {"project_id", "name"})
    },
    indexes = {
        @Index(name = "idx_event_project_id", columnList = "project_id"),
        @Index(name = "idx_event_name", columnList = "name")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String exchange;
    
    @Column(name = "routing_key", nullable = false)
    private String routingKey;
    
    @Column(name = "fanout_enabled", nullable = false)
    private Boolean fanoutEnabled = false;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

