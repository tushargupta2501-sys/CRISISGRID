
package com.crisisgrid.incident.dto;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import com.crisisgrid.incident.domain.IncidentType;

import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        String description,
        IncidentType type,
        Integer peopleAffected,
        Double latitude,
        Double longitude,
        IncidentStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public IncidentResponse(Incident incident) {
        this(
                incident.getId(),
                incident.getDescription(),
                incident.getType(),
                incident.getPeopleAffected(),
                incident.getLatitude(),
                incident.getLongitude(),
                incident.getStatus(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }
}
