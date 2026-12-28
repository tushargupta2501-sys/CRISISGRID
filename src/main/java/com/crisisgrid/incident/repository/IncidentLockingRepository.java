
package com.crisisgrid.incident.repository;

import com.crisisgrid.incident.domain.Incident;

import java.util.Optional;
import java.util.UUID;

public interface IncidentLockingRepository {

    Optional<Incident> findByIdForUpdate(UUID id);
}
