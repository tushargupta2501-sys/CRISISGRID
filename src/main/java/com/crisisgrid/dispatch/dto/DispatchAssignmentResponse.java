
package com.crisisgrid.dispatch.dto;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchStatus;

import java.time.Instant;
import java.util.UUID;

public record DispatchAssignmentResponse(
        UUID id,
        UUID incidentId,
        UUID resourceId,
        UUID responderId,
        DispatchStatus status,
        Instant assignedAt,
        Instant dispatchedAt,
        Instant completedAt,
        Instant cancelledAt,
        Instant updatedAt
) {

    public DispatchAssignmentResponse(DispatchAssignment assignment) {
        this(
                assignment.getId(),
                assignment.getIncidentId(),
                assignment.getResourceId(),
                assignment.getResponderId(),
                assignment.getStatus(),
                assignment.getAssignedAt(),
                assignment.getDispatchedAt(),
                assignment.getCompletedAt(),
                assignment.getCancelledAt(),
                assignment.getUpdatedAt()
        );
    }
}
