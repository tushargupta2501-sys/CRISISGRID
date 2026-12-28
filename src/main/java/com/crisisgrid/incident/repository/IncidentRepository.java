package com.crisisgrid.incident.repository;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository extends IncidentLockingRepository {

    Incident save(Incident incident);

    Optional<Incident> findById(UUID id);

    List<Incident> findAll();

    boolean updateStatusIfCurrent(
            UUID id,
            IncidentStatus expectedStatus,
            IncidentStatus newStatus
    );

    @Override
    default Optional<Incident> findByIdForUpdate(UUID id) {
        return findById(id);
    }
}