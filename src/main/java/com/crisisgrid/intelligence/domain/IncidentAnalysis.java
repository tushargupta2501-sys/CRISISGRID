
package com.crisisgrid.intelligence.domain;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class IncidentAnalysis {

    private final UUID id;
    private final UUID incidentId;

    private final String summary;
    private final IncidentType suggestedIncidentType;
    private final IncidentSeverity suggestedSeverity;
    private final Integer estimatedAffectedPeople;
    private final InfrastructureRisk suggestedInfrastructureRisk;

    private final List<String> reportedFacts;
    private final List<String> inferredDetails;
    private final List<String> missingInformation;

    private final double confidenceScore;
    private final String reasoning;

    private final Instant analyzedAt;

    public IncidentAnalysis(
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
            String reasoning
    ) {
        this(
                UUID.randomUUID(),
                incidentId,
                summary,
                suggestedIncidentType,
                suggestedSeverity,
                estimatedAffectedPeople,
                suggestedInfrastructureRisk,
                reportedFacts,
                inferredDetails,
                missingInformation,
                confidenceScore,
                reasoning,
                Instant.now()
        );
    }

    private IncidentAnalysis(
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
        this.id = id;
        this.incidentId = incidentId;
        this.summary = summary;
        this.suggestedIncidentType = suggestedIncidentType;
        this.suggestedSeverity = suggestedSeverity;
        this.estimatedAffectedPeople = estimatedAffectedPeople;
        this.suggestedInfrastructureRisk = suggestedInfrastructureRisk;
        this.reportedFacts = List.copyOf(reportedFacts);
        this.inferredDetails = List.copyOf(inferredDetails);
        this.missingInformation = List.copyOf(missingInformation);
        this.confidenceScore = confidenceScore;
        this.reasoning = reasoning;
        this.analyzedAt = analyzedAt;
    }

    public static IncidentAnalysis reconstruct(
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
        return new IncidentAnalysis(
                id,
                incidentId,
                summary,
                suggestedIncidentType,
                suggestedSeverity,
                estimatedAffectedPeople,
                suggestedInfrastructureRisk,
                reportedFacts,
                inferredDetails,
                missingInformation,
                confidenceScore,
                reasoning,
                analyzedAt
        );
    }

    public UUID getId() {
        return id;
    }

    public UUID getIncidentId() {
        return incidentId;
    }

    public String getSummary() {
        return summary;
    }

    public IncidentType getSuggestedIncidentType() {
        return suggestedIncidentType;
    }

    public IncidentSeverity getSuggestedSeverity() {
        return suggestedSeverity;
    }

    public Integer getEstimatedAffectedPeople() {
        return estimatedAffectedPeople;
    }

    public InfrastructureRisk getSuggestedInfrastructureRisk() {
        return suggestedInfrastructureRisk;
    }

    public List<String> getReportedFacts() {
        return reportedFacts;
    }

    public List<String> getInferredDetails() {
        return inferredDetails;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public String getReasoning() {
        return reasoning;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }
}
