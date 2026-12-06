
package com.crisisgrid.incident.repository;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Repository
public class InMemoryIncidentRepository implements IncidentRepository {

    private final Map<UUID, Incident> incidents = new ConcurrentHashMap<>();

    @Override
    public Incident save(Incident incident) {
        incidents.put(incident.getId(), incident);
        return incident;
    }

    @Override
    public Optional<Incident> findById(UUID id) {
        return Optional.ofNullable(incidents.get(id));
    }

    @Override
    public List<Incident> findAll() {
        return List.copyOf(incidents.values());
    }

    @Override
    public boolean updateStatusIfCurrent(
            UUID id,
            IncidentStatus expectedStatus,
            IncidentStatus newStatus
    ) {
        AtomicBoolean updated = new AtomicBoolean(false);

        incidents.computeIfPresent(id, (incidentId, incident) -> {

            if (incident.getStatus() == expectedStatus) {
                incident.updateStatus(newStatus);
                updated.set(true);
            }

            return incident;
        });

        return updated.get();
    }
}
