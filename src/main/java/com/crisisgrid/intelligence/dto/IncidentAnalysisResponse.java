
package com.crisisgrid.intelligence.dto;

import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record IncidentAnalysisResponse(
        UUID id,
        UUID incidentId,
        String summary,
        IncidentType suggestedIncidentType,
        IncidentSeverity suggestedSeverity,
        Integer estimatedAffectedPeople,
        InfrastructureRisk suggestedInfrastructureRisk,
        List<String> reportedFacts,
        List<String> inferredDetails,
        List<String> missingInformation,
        double confidenceScore,
        String reasoning,
        Instant analyzedAt
) {

    public IncidentAnalysisResponse(IncidentAnalysis analysis) {
        this(
                analysis.getId(),
                analysis.getIncidentId(),
                analysis.getSummary(),
                analysis.getSuggestedIncidentType(),
                analysis.getSuggestedSeverity(),
                analysis.getEstimatedAffectedPeople(),
                analysis.getSuggestedInfrastructureRisk(),
                analysis.getReportedFacts(),
                analysis.getInferredDetails(),
                analysis.getMissingInformation(),
                analysis.getConfidenceScore(),
                analysis.getReasoning(),
                analysis.getAnalyzedAt()
        );
    }
}
