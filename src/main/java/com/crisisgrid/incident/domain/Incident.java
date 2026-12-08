
package com.crisisgrid.incident.domain;

import java.time.Instant;
import java.util.UUID;

public class Incident {

    private final UUID id;
    private final String description;
    private final IncidentType type;
    private final Integer peopleAffected;
    private final Double latitude;
    private final Double longitude;

    private IncidentStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Incident(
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
        this.id = id;
        this.description = description;
        this.type = type;
        this.peopleAffected = peopleAffected;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Incident report(
            String description,
            IncidentType type,
            Integer peopleAffected,
            Double latitude,
            Double longitude
    ) {
        Instant now = Instant.now();

        return new Incident(
                UUID.randomUUID(),
                description,
                type,
                peopleAffected,
                latitude,
                longitude,
                IncidentStatus.REPORTED,
                now,
                now
        );
    }

    public void updateStatus(IncidentStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public IncidentType getType() {
        return type;
    }

    public Integer getPeopleAffected() {
        return peopleAffected;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public static Incident reconstruct(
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
        return new Incident(
                id,
                description,
                type,
                peopleAffected,
                latitude,
                longitude,
                status,
                createdAt,
                updatedAt
        );
    }
}
