
package com.crisisgrid.resources.service;

import com.crisisgrid.common.exception.ResourceNotFoundException;
import com.crisisgrid.common.exception.InvalidResourceStatusTransitionException;
import com.crisisgrid.incident.dto.IncidentResponse;
import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.dto.CreateResourceRequest;
import com.crisisgrid.resources.dto.ResourceResponse;
import com.crisisgrid.resources.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public ResourceResponse registerResource(CreateResourceRequest request) {

        Resource resource = Resource.register(
                request.name(),
                request.type(),
                request.latitude(),
                request.longitude()
        );

        Resource savedResource = resourceRepository.save(resource);

        return new ResourceResponse(savedResource);
    }

    public List<ResourceResponse> getAllResources() {

        return resourceRepository.findAll()
                .stream()
                .map(ResourceResponse::new)
                .toList();
    }

    public ResourceResponse getResourceById(UUID id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource not found with ID: " + id
                ));

        return new ResourceResponse(resource);
    }

    public ResourceResponse updateResourceStatus(
            UUID id,
            ResourceStatus requestedStatus
    ) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource not found with ID: " + id
                ));

        ResourceStatus currentStatus = resource.getStatus();

        boolean validTransition = switch (currentStatus) {
            case AVAILABLE -> requestedStatus == ResourceStatus.MAINTENANCE
                    || requestedStatus == ResourceStatus.OFFLINE
                    || requestedStatus == ResourceStatus.BUSY;

            case RESERVED -> requestedStatus == ResourceStatus.ASSIGNED
                    || requestedStatus == ResourceStatus.AVAILABLE;

            case ASSIGNED -> requestedStatus == ResourceStatus.EN_ROUTE
                    || requestedStatus == ResourceStatus.AVAILABLE;

            case EN_ROUTE -> requestedStatus == ResourceStatus.ON_SCENE;

            case ON_SCENE -> requestedStatus == ResourceStatus.BUSY
                    || requestedStatus == ResourceStatus.AVAILABLE;

            case BUSY -> requestedStatus == ResourceStatus.AVAILABLE
                    || requestedStatus == ResourceStatus.MAINTENANCE;

            case MAINTENANCE, OFFLINE ->
                    requestedStatus == ResourceStatus.AVAILABLE;
        };

        if (!validTransition) {
            throw new InvalidResourceStatusTransitionException(
                    "Invalid resource status transition: "
                            + currentStatus + " -> " + requestedStatus
            );
        }

        boolean updated = resourceRepository.updateStatusIfCurrent(
                id,
                currentStatus,
                requestedStatus
        );

        if (!updated) {
            throw new InvalidResourceStatusTransitionException(
                    "Resource status changed before the update could be completed. "
                            + "Please retrieve the latest resource status and retry."
            );
        }

        Resource updatedResource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource not found with ID: " + id
                ));

        return new ResourceResponse(updatedResource);
    }

    public ResourceResponse updateResourceLocation(
            UUID id,
            double latitude,
            double longitude
    ) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource not found with ID: " + id
                ));

        resource.updateLocation(latitude, longitude);

        Resource updatedResource = resourceRepository.save(resource);

        return new ResourceResponse(updatedResource);
    }
}
