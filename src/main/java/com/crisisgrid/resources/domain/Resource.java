package com.crisisgrid.resources.domain;

import java.time.Instant;
import java.util.UUID;

public class Resource {

    private final UUID id;
    private final String name;
    private final ResourceType type;

    private double latitude;
    private double longitude;

    private ResourceStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Resource(
            UUID id,
            String name,
            ResourceType type,
            double latitude,
            double longitude,
            ResourceStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Resource register(
            String name,
            ResourceType type,
            double latitude,
            double longitude
    ) {
        Instant now = Instant.now();

        return new Resource(
                UUID.randomUUID(),
                name,
                type,
                latitude,
                longitude,
                ResourceStatus.AVAILABLE,
                now,
                now
        );
    }

    public static Resource reconstruct(
            UUID id,
            String name,
            ResourceType type,
            double latitude,
            double longitude,
            ResourceStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Resource(
                id,
                name,
                type,
                latitude,
                longitude,
                status,
                createdAt,
                updatedAt
        );
    }

    public void updateStatus(ResourceStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void updateLocation(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ResourceType getType() {
        return type;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}