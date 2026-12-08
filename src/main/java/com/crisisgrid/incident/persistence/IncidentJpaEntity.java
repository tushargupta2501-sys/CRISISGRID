package com.crisisgrid.incident.persistence;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import com.crisisgrid.incident.domain.IncidentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incidents")
public class IncidentJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_type")
    private IncidentType type;

    @Column(name = "people_affected")
    private Integer peopleAffected;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected IncidentJpaEntity() {
    }

    public IncidentJpaEntity(Incident incident) {
        this.id = incident.getId();
        this.description = incident.getDescription();
        this.type = incident.getType();
        this.peopleAffected = incident.getPeopleAffected();
        this.latitude = incident.getLatitude();
        this.longitude = incident.getLongitude();
        this.status = incident.getStatus();
        this.createdAt = incident.getCreatedAt();
        this.updatedAt = incident.getUpdatedAt();
    }

    public Incident toDomain() {
        return Incident.reconstruct(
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
}