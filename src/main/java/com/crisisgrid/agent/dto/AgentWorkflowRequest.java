
package com.crisisgrid.agent.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AgentWorkflowRequest(

        @NotNull(message = "Incident ID is required")
        UUID incidentId

) {}
