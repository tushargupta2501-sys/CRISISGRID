
package com.crisisgrid.intelligence.persistence;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "incident_analyses")
public class IncidentAnalysisJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID incidentId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentType suggestedIncidentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentSeverity suggestedSeverity;

    private Integer estimatedAffectedPeople;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InfrastructureRisk suggestedInfrastructureRisk;

    @ElementCollection
    @CollectionTable(
            name = "incident_analysis_reported_facts",
            joinColumns = @JoinColumn(name = "analysis_id")
    )
    @Column(name = "fact", nullable = false, columnDefinition = "TEXT")
    private List<String> reportedFacts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "incident_analysis_inferred_details",
            joinColumns = @JoinColumn(name = "analysis_id")
    )
    @Column(name = "detail", nullable = false, columnDefinition = "TEXT")
    private List<String> inferredDetails = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "incident_analysis_missing_information",
            joinColumns = @JoinColumn(name = "analysis_id")
    )
    @Column(name = "information", nullable = false, columnDefinition = "TEXT")
    private List<String> missingInformation = new ArrayList<>();

    @Column(nullable = false)
    private double confidenceScore;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Column(nullable = false)
    private Instant analyzedAt;

    protected IncidentAnalysisJpaEntity() {
    }

    public IncidentAnalysisJpaEntity(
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
        this.reportedFacts = new ArrayList<>(reportedFacts);
        this.inferredDetails = new ArrayList<>(inferredDetails);
        this.missingInformation = new ArrayList<>(missingInformation);
        this.confidenceScore = confidenceScore;
        this.reasoning = reasoning;
        this.analyzedAt = analyzedAt;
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
