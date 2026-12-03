
package com.crisisgrid.intelligence.dto;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;

import java.util.List;

public record IncidentIntelligenceResponse(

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
}
