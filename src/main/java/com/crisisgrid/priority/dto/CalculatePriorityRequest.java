package com.crisisgrid.priority.dto;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CalculatePriorityRequest(

        @NotNull(message = "Incident severity is required")
        IncidentSeverity severity,

        @Min(value = 0, message = "Affected people cannot be negative")
        int affectedPeople,

        @Min(value = 0, message = "Waiting time cannot be negative")
        long waitingTimeMinutes,

        @NotNull(message = "Incident type is required")
        IncidentType incidentType,

        @NotNull(message = "Infrastructure risk is required")
        InfrastructureRisk infrastructureRisk

) {}