package com.crisisgrid.resources.dto;

import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.domain.ResourceType;

import java.time.Instant;
import java.util.UUID;

public record ResourceResponse(
        UUID id,
        String name,
        ResourceType type,
        double latitude,
        double longitude,
        ResourceStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public ResourceResponse(Resource resource) {
        this(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getLatitude(),
                resource.getLongitude(),
                resource.getStatus(),
                resource.getCreatedAt(),
                resource.getUpdatedAt()
        );
    }
}