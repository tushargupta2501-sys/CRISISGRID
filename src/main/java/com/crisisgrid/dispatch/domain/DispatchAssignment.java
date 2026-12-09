package com.crisisgrid.dispatch.domain;

import java.time.Instant;
import java.util.UUID;

public class DispatchAssignment {

    private final UUID id;
    private final UUID incidentId;
    private final UUID resourceId;
    private final UUID responderId;

    private DispatchStatus status;

    private final Instant assignedAt;
    private Instant dispatchedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private Instant updatedAt;

    private DispatchAssignment(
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
        this.id = id;
        this.incidentId = incidentId;
        this.resourceId = resourceId;
        this.responderId = responderId;
        this.status = status;
        this.assignedAt = assignedAt;
        this.dispatchedAt = dispatchedAt;
        this.completedAt = completedAt;
        this.cancelledAt = cancelledAt;
        this.updatedAt = updatedAt;
    }

    public static DispatchAssignment assign(
            UUID incidentId,
            UUID resourceId,
            UUID responderId
    ) {
        Instant now = Instant.now();

        return new DispatchAssignment(
                UUID.randomUUID(),
                incidentId,
                resourceId,
                responderId,
                DispatchStatus.ASSIGNED,
                now,
                null,
                null,
                null,
                now
        );
    }

    public static DispatchAssignment reconstruct(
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
        return new DispatchAssignment(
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

    public void dispatch() {
        if (status != DispatchStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only assigned resources can be dispatched."
            );
        }

        Instant now = Instant.now();

        this.status = DispatchStatus.DISPATCHED;
        this.dispatchedAt = now;
        this.updatedAt = now;
    }

    public void markEnRoute() {
        if (status != DispatchStatus.DISPATCHED) {
            throw new IllegalStateException(
                    "Only dispatched assignments can be marked en route."
            );
        }

        this.status = DispatchStatus.EN_ROUTE;
        this.updatedAt = Instant.now();
    }

    public void markArrived() {
        if (status != DispatchStatus.EN_ROUTE) {
            throw new IllegalStateException(
                    "Only assignments en route can be marked as arrived."
            );
        }

        this.status = DispatchStatus.ON_SCENE;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (status != DispatchStatus.ON_SCENE) {
            throw new IllegalStateException(
                    "Only assignments on scene can be completed."
            );
        }

        Instant now = Instant.now();

        this.status = DispatchStatus.COMPLETED;
        this.completedAt = now;
        this.updatedAt = now;
    }

    public void cancel() {
        if (status != DispatchStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only assignments that have not been dispatched can be cancelled."
            );
        }

        Instant now = Instant.now();

        this.status = DispatchStatus.CANCELLED;
        this.cancelledAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getIncidentId() {
        return incidentId;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public UUID getResponderId() {
        return responderId;
    }

    public DispatchStatus getStatus() {
        return status;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}