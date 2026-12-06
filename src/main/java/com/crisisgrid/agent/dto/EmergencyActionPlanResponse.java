
package com.crisisgrid.agent.dto;

import com.crisisgrid.agent.domain.AgentStageResults;
import com.crisisgrid.agent.domain.AgentWorkflowStatus;
import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.dispatch.domain.DispatchCandidate;
import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.priority.dto.PriorityCalculationResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EmergencyActionPlanResponse(
        UUID incidentId,
        AgentWorkflowStatus workflowStatus,
        Instant generatedAt,
        IncidentAnalysis intelligence,
        List<DuplicateAssessment> possibleDuplicates,
        PriorityCalculationResponse provisionalPriority,
        List<DispatchCandidate> dispatchRecommendations,
        AgentStageResults stageResults
) {}
