
package com.crisisgrid.incident.domain;

import java.time.Instant;
import java.util.UUID;

public class Incident {

    private final UUID id;
    private final String description;
    private final IncidentType type;
    private final int peopleAffected;
    private final double latitude;
    private final double longitude;

    private IncidentStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Incident(
            UUID id,
            String description,
            IncidentType type,
            int peopleAffected,
            double latitude,
            double longitude,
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

    // Creates a new incident with its initial status and timestamps
    public static Incident report(
            String description,
            IncidentType type,
            int peopleAffected,
            double latitude,
            double longitude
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

    // Updates the incident status and records the update time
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

    public int getPeopleAffected() {
        return peopleAffected;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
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
}
