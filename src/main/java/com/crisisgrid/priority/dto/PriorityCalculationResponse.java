package com.crisisgrid.priority.dto;

import com.crisisgrid.priority.domain.IncidentPriority;

public record PriorityCalculationResponse(
        int totalScore,
        IncidentPriority priority,
        int severityScore,
        int affectedPeopleScore,
        int waitingTimeScore,
        int incidentTypeScore,
        int infrastructureRiskScore,
        String explanation
) {}