package com.crisisgrid.priority.service;

import com.crisisgrid.priority.domain.IncidentPriority;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.dto.PriorityCalculationResponse;
import org.springframework.stereotype.Service;

@Service
public class PriorityCalculationService {

    private final SeverityScoringService severityScoringService;
    private final AffectedPeopleScoringService affectedPeopleScoringService;
    private final WaitingTimeScoringService waitingTimeScoringService;
    private final IncidentTypeScoringService incidentTypeScoringService;
    private final InfrastructureRiskScoringService infrastructureRiskScoringService;

    public PriorityCalculationService(
            SeverityScoringService severityScoringService,
            AffectedPeopleScoringService affectedPeopleScoringService,
            WaitingTimeScoringService waitingTimeScoringService,
            IncidentTypeScoringService incidentTypeScoringService,
            InfrastructureRiskScoringService infrastructureRiskScoringService
    ) {
        this.severityScoringService = severityScoringService;
        this.affectedPeopleScoringService = affectedPeopleScoringService;
        this.waitingTimeScoringService = waitingTimeScoringService;
        this.incidentTypeScoringService = incidentTypeScoringService;
        this.infrastructureRiskScoringService = infrastructureRiskScoringService;
    }

    public PriorityCalculationResponse calculatePriority(
            IncidentSeverity severity,
            int affectedPeople,
            long waitingTimeMinutes,
            IncidentType incidentType,
            InfrastructureRisk infrastructureRisk
    ) {

        int severityScore = severityScoringService.calculateScore(severity);

        int affectedPeopleScore =
                affectedPeopleScoringService.calculateScore(affectedPeople);

        int waitingTimeScore =
                waitingTimeScoringService.calculateScore(waitingTimeMinutes);

        int incidentTypeScore =
                incidentTypeScoringService.calculateScore(incidentType);

        int infrastructureRiskScore =
                infrastructureRiskScoringService.calculateScore(infrastructureRisk);

        int totalScore = severityScore
                + affectedPeopleScore
                + waitingTimeScore
                + incidentTypeScore
                + infrastructureRiskScore;

        IncidentPriority priority = determinePriority(totalScore);

        String explanation = "Priority calculated from severity, affected people, "
                + "waiting time, incident type, and infrastructure risk.";

        return new PriorityCalculationResponse(
                totalScore,
                priority,
                severityScore,
                affectedPeopleScore,
                waitingTimeScore,
                incidentTypeScore,
                infrastructureRiskScore,
                explanation
        );
    }

    private IncidentPriority determinePriority(int score) {

        if (score >= 70) {
            return IncidentPriority.CRITICAL;
        }

        if (score >= 45) {
            return IncidentPriority.HIGH;
        }

        if (score >= 25) {
            return IncidentPriority.MEDIUM;
        }

        return IncidentPriority.LOW;
    }
}