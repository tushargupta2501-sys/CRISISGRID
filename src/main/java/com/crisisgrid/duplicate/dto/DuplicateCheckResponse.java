package com.crisisgrid.duplicate.dto;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.domain.DuplicateStatus;

import java.time.Instant;
import java.util.UUID;

public record DuplicateCheckResponse(
        UUID assessmentId,
        UUID originalIncidentId,
        UUID suspectedDuplicateIncidentId,
        double textSimilarity,
        double geographicSimilarity,
        double timeSimilarity,
        double overallSimilarity,
        DuplicateStatus status,
        Instant assessedAt
) {

    public DuplicateCheckResponse(DuplicateAssessment assessment) {
        this(
                assessment.getId(),
                assessment.getOriginalIncidentId(),
                assessment.getSuspectedDuplicateIncidentId(),
                assessment.getTextSimilarity(),
                assessment.getGeographicSimilarity(),
                assessment.getTimeSimilarity(),
                assessment.getOverallSimilarity(),
                assessment.getStatus(),
                assessment.getAssessedAt()
        );
    }
}