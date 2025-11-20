package com.eventregistry.repository;

import com.eventregistry.entity.EventVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventVersionRepository extends JpaRepository<EventVersion, UUID> {
    List<EventVersion> findByEventId(UUID eventId);
    Optional<EventVersion> findByEventIdAndVersion(UUID eventId, String version);
    
    @Query("SELECT ev FROM EventVersion ev WHERE ev.event.id = :eventId ORDER BY ev.createdAt DESC")
    List<EventVersion> findByEventIdOrderByCreatedAtDesc(UUID eventId);
    
    @Query("SELECT ev FROM EventVersion ev WHERE ev.event.id = :eventId AND ev.status = 'ACTIVE' ORDER BY ev.createdAt DESC")
    List<EventVersion> findLatestActiveVersionByEventId(UUID eventId);
}

