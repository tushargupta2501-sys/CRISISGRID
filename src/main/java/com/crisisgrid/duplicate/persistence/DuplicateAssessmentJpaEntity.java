
package com.crisisgrid.duplicate.persistence;

import com.crisisgrid.duplicate.domain.DuplicateStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "duplicate_assessments")
public class DuplicateAssessmentJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID originalIncidentId;

    @Column(nullable = false)
    private UUID suspectedDuplicateIncidentId;

    @Column(nullable = false)
    private double textSimilarity;

    @Column(nullable = false)
    private double geographicSimilarity;

    @Column(nullable = false)
    private double timeSimilarity;

    @Column(nullable = false)
    private double overallSimilarity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DuplicateStatus status;

    @Column(nullable = false)
    private Instant assessedAt;

    private Instant reviewedAt;

    protected DuplicateAssessmentJpaEntity() {
    }

    public DuplicateAssessmentJpaEntity(
            UUID id,
            UUID originalIncidentId,
            UUID suspectedDuplicateIncidentId,
            double textSimilarity,
            double geographicSimilarity,
            double timeSimilarity,
            double overallSimilarity,
            DuplicateStatus status,
            Instant assessedAt,
            Instant reviewedAt
    ) {
        this.id = id;
        this.originalIncidentId = originalIncidentId;
        this.suspectedDuplicateIncidentId = suspectedDuplicateIncidentId;
        this.textSimilarity = textSimilarity;
        this.geographicSimilarity = geographicSimilarity;
        this.timeSimilarity = timeSimilarity;
        this.overallSimilarity = overallSimilarity;
        this.status = status;
        this.assessedAt = assessedAt;
        this.reviewedAt = reviewedAt;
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
