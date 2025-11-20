package com.eventregistry.repository;

import com.eventregistry.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByProjectId(UUID projectId);
    Optional<Event> findByProjectIdAndName(UUID projectId, String name);
}

