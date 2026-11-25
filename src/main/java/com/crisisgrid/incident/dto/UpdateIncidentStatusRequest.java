
package com.crisisgrid.incident.dto;

import com.crisisgrid.incident.domain.IncidentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateIncidentStatusRequest(

        @NotNull(message = "Incident status is required")
        IncidentStatus status

) {}
