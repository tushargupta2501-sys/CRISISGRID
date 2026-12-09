
package com.crisisgrid.dispatch.persistence;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dispatch_assignments")
public class DispatchAssignmentJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID incidentId;

    @Column(nullable = false)
    private UUID resourceId;

    @Column(nullable = false)
    private UUID responderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DispatchStatus status;

    @Column(nullable = false, updatable = false)
    private Instant assignedAt;

    private Instant dispatchedAt;

    private Instant completedAt;

    private Instant cancelledAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected DispatchAssignmentJpaEntity() {
    }

    public DispatchAssignmentJpaEntity(DispatchAssignment assignment) {
        this.id = assignment.getId();
        this.incidentId = assignment.getIncidentId();
        this.resourceId = assignment.getResourceId();
        this.responderId = assignment.getResponderId();
        this.status = assignment.getStatus();
        this.assignedAt = assignment.getAssignedAt();
        this.dispatchedAt = assignment.getDispatchedAt();
        this.completedAt = assignment.getCompletedAt();
        this.cancelledAt = assignment.getCancelledAt();
        this.updatedAt = assignment.getUpdatedAt();
    }

    public DispatchAssignment toDomain() {
        return DispatchAssignment.reconstruct(
                id,
                incidentId,
                resourceId,
                responderId,
                status,
                assignedAt,
                dispatchedAt,
                completedAt,
                cancelledAt,
                updatedAt
        );
    }
}
