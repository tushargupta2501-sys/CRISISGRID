package com.crisisgrid.duplicate.domain;

import java.time.Instant;
import java.util.UUID;

public class DuplicateAssessment {

    private final UUID id;
    private final UUID originalIncidentId;
    private final UUID suspectedDuplicateIncidentId;

    private final double textSimilarity;
    private final double geographicSimilarity;
    private final double timeSimilarity;
    private final double overallSimilarity;

    private DuplicateStatus status;

    private final Instant assessedAt;
    private Instant reviewedAt;

    public DuplicateAssessment(
            UUID originalIncidentId,
            UUID suspectedDuplicateIncidentId,
            double textSimilarity,
            double geographicSimilarity,
            double timeSimilarity,
            double overallSimilarity,
            DuplicateStatus status
    ) {
        this.id = UUID.randomUUID();
        this.originalIncidentId = originalIncidentId;
        this.suspectedDuplicateIncidentId = suspectedDuplicateIncidentId;
        this.textSimilarity = textSimilarity;
        this.geographicSimilarity = geographicSimilarity;
        this.timeSimilarity = timeSimilarity;
        this.overallSimilarity = overallSimilarity;
        this.status = status;
        this.assessedAt = Instant.now();
    }

    public void confirm() {
        this.status = DuplicateStatus.CONFIRMED;
        this.reviewedAt = Instant.now();
    }

    public void reject() {
        this.status = DuplicateStatus.REJECTED;
        this.reviewedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOriginalIncidentId() {
        return originalIncidentId;
    }

    public UUID getSuspectedDuplicateIncidentId() {
        return suspectedDuplicateIncidentId;
    }

    public double getTextSimilarity() {
        return textSimilarity;
    }

    public double getGeographicSimilarity() {
        return geographicSimilarity;
    }

    public double getTimeSimilarity() {
        return timeSimilarity;
    }

    public double getOverallSimilarity() {
        return overallSimilarity;
    }

    public DuplicateStatus getStatus() {
        return status;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}