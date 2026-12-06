
package com.crisisgrid.dispatch.service;

import com.crisisgrid.common.exception.ResourceNotFoundException;
import com.crisisgrid.dispatch.exception.ResourceReservationException;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ResourceReservationService {

    private final ResourceRepository resourceRepository;

    public ResourceReservationService(
            ResourceRepository resourceRepository
    ) {
        this.resourceRepository = resourceRepository;
    }

    public void reserveResource(UUID resourceId) {

        boolean reserved = resourceRepository.reserveIfAvailable(resourceId);

        if (reserved) {
            return;
        }

        boolean resourceExists = resourceRepository.findById(resourceId)
                .isPresent();

        if (!resourceExists) {
            throw new ResourceNotFoundException(
                    "Resource not found with ID: " + resourceId
            );
        }

        throw new ResourceReservationException(
                "Resource is no longer available for reservation."
        );
    }

    public void releaseResource(UUID resourceId) {

        boolean released = resourceRepository.updateStatusIfCurrent(
                resourceId,
                ResourceStatus.RESERVED,
                ResourceStatus.AVAILABLE
        );

        if (!released) {
            throw new ResourceReservationException(
                    "Unable to release reserved resource."
            );
        }
    }
}
