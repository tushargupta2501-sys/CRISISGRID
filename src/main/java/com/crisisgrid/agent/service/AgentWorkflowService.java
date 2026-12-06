
package com.crisisgrid.agent.service;

import com.crisisgrid.agent.domain.AgentStageResult;
import com.crisisgrid.agent.domain.AgentStageResults;
import com.crisisgrid.agent.domain.AgentStageStatus;
import com.crisisgrid.agent.domain.AgentWorkflowStatus;
import com.crisisgrid.agent.dto.EmergencyActionPlanResponse;
import com.crisisgrid.common.exception.IncidentNotFoundException;
import com.crisisgrid.dispatch.domain.DispatchCandidate;
import com.crisisgrid.dispatch.service.DispatchCandidateSelectionService;
import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.service.DuplicateDetectionService;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.incident.repository.IncidentRepository;
import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.service.IncidentIntelligenceService;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import com.crisisgrid.priority.dto.PriorityCalculationResponse;
import com.crisisgrid.priority.service.PriorityCalculationService;
import com.crisisgrid.responder.repository.ResponderRepository;
import com.crisisgrid.resources.repository.ResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AgentWorkflowService {

    private static final Logger log =
            LoggerFactory.getLogger(AgentWorkflowService.class);

    private static final double AVERAGE_RESPONSE_SPEED_KMH = 40.0;

    private final IncidentRepository incidentRepository;
    private final IncidentIntelligenceService intelligenceService;
    private final DuplicateDetectionService duplicateDetectionService;
    private final PriorityCalculationService priorityCalculationService;
    private final DispatchCandidateSelectionService dispatchCandidateSelectionService;
    private final ResourceRepository resourceRepository;
    private final ResponderRepository responderRepository;

    public AgentWorkflowService(
            IncidentRepository incidentRepository,
            IncidentIntelligenceService intelligenceService,
            DuplicateDetectionService duplicateDetectionService,
            PriorityCalculationService priorityCalculationService,
            DispatchCandidateSelectionService dispatchCandidateSelectionService,
            ResourceRepository resourceRepository,
            ResponderRepository responderRepository
    ) {
        this.incidentRepository = incidentRepository;
        this.intelligenceService = intelligenceService;
        this.duplicateDetectionService = duplicateDetectionService;
        this.priorityCalculationService = priorityCalculationService;
        this.dispatchCandidateSelectionService =
                dispatchCandidateSelectionService;
        this.resourceRepository = resourceRepository;
        this.responderRepository = responderRepository;
    }

    public EmergencyActionPlanResponse analyzeIncident(UUID incidentId) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "Incident not found with ID: " + incidentId
                ));

        IncidentAnalysis intelligence = null;
        List<DuplicateAssessment> duplicates = List.of();
        PriorityCalculationResponse priority = null;
        List<DispatchCandidate> dispatchRecommendations = List.of();

        AgentStageResult intelligenceResult;
        AgentStageResult duplicateResult;
        AgentStageResult priorityResult;
        AgentStageResult dispatchResult;

        // Stage 1: AI incident intelligence
        try {
            intelligence = intelligenceService.analyzeIncident(incidentId);

            intelligenceResult = new AgentStageResult(
                    "AI_INTELLIGENCE",
                    AgentStageStatus.SUCCESS,
                    "Incident intelligence analysis completed."
            );
        } catch (Exception exception) {
            log.error(
                    "AI intelligence stage failed for incident {}",
                    incidentId,
                    exception
            );

            intelligenceResult = new AgentStageResult(
                    "AI_INTELLIGENCE",
                    AgentStageStatus.FAILED,
                    "AI incident analysis is currently unavailable."
            );
        }

        // Stage 2: Duplicate incident detection
        if (incident.getLatitude() == null
                || incident.getLongitude() == null) {

            duplicateResult = new AgentStageResult(
                    "DUPLICATE_DETECTION",
                    AgentStageStatus.UNAVAILABLE,
                    "Incident location is required for duplicate detection."
            );

        } else {
            try {
                duplicates = duplicateDetectionService.detectDuplicates(
                        incidentId
                );

                duplicateResult = new AgentStageResult(
                        "DUPLICATE_DETECTION",
                        AgentStageStatus.SUCCESS,
                        "Duplicate incident assessment completed."
                );
            } catch (Exception exception) {
                log.error(
                        "Duplicate detection stage failed for incident {}",
                        incidentId,
                        exception
                );

                duplicateResult = new AgentStageResult(
                        "DUPLICATE_DETECTION",
                        AgentStageStatus.FAILED,
                        "Duplicate detection could not be completed."
                );
            }
        }

        // Stage 3: Provisional priority calculation
        IncidentSeverity severity = intelligence == null
                ? null
                : intelligence.getSuggestedSeverity();

        InfrastructureRisk infrastructureRisk = intelligence == null
                ? null
                : intelligence.getSuggestedInfrastructureRisk();

        IncidentType incidentType = incident.getType();

        if (incidentType == null && intelligence != null) {
            incidentType = intelligence.getSuggestedIncidentType();
        }

        Integer affectedPeople = incident.getPeopleAffected();

        if (affectedPeople == null && intelligence != null) {
            affectedPeople = intelligence.getEstimatedAffectedPeople();
        }

        if (severity == null
                || infrastructureRisk == null
                || incidentType == null
                || affectedPeople == null) {

            priorityResult = new AgentStageResult(
                    "PRIORITY_CALCULATION",
                    AgentStageStatus.UNAVAILABLE,
                    "Required severity, infrastructure risk, incident type, "
                            + "or affected people information is unavailable."
            );

        } else {
            try {
                long waitingTimeMinutes = Math.max(
                        0,
                        Duration.between(
                                incident.getCreatedAt(),
                                Instant.now()
                        ).toMinutes()
                );

                priority = priorityCalculationService.calculatePriority(
                        severity,
                        affectedPeople,
                        waitingTimeMinutes,
                        incidentType,
                        infrastructureRisk
                );

                priorityResult = new AgentStageResult(
                        "PRIORITY_CALCULATION",
                        AgentStageStatus.SUCCESS,
                        "Provisional priority calculated. Operator approval required."
                );

            } catch (Exception exception) {
                log.error(
                        "Priority calculation stage failed for incident {}",
                        incidentId,
                        exception
                );

                priorityResult = new AgentStageResult(
                        "PRIORITY_CALCULATION",
                        AgentStageStatus.FAILED,
                        "Provisional priority could not be calculated."
                );
            }
        }

        // Stage 4: Dispatch recommendations
        if (incident.getType() == null
                || incident.getLatitude() == null
                || incident.getLongitude() == null) {

            dispatchResult = new AgentStageResult(
                    "DISPATCH_RECOMMENDATION",
                    AgentStageStatus.UNAVAILABLE,
                    "Recorded incident type and location are required "
                            + "for dispatch recommendations."
            );

        } else {
            try {
                dispatchRecommendations =
                        dispatchCandidateSelectionService.findDispatchCandidates(
                                incident,
                                resourceRepository.findAll(),
                                AVERAGE_RESPONSE_SPEED_KMH
                        );

                dispatchResult = new AgentStageResult(
                        "DISPATCH_RECOMMENDATION",
                        AgentStageStatus.SUCCESS,
                        dispatchRecommendations.isEmpty()
                                ? "No suitable available dispatch candidates found."
                                : "Dispatch recommendations generated. "
                                  + "No resources or responders were reserved."
                );

            } catch (Exception exception) {
                log.error(
                        "Dispatch recommendation stage failed for incident {}",
                        incidentId,
                        exception
                );

                dispatchResult = new AgentStageResult(
                        "DISPATCH_RECOMMENDATION",
                        AgentStageStatus.FAILED,
                        "Dispatch recommendations could not be generated."
                );
            }
        }

        AgentStageResults stageResults = new AgentStageResults(
                intelligenceResult,
                duplicateResult,
                priorityResult,
                dispatchResult
        );

        AgentWorkflowStatus workflowStatus =
                determineWorkflowStatus(stageResults);

        return new EmergencyActionPlanResponse(
                incidentId,
                workflowStatus,
                Instant.now(),
                intelligence,
                duplicates,
                priority,
                dispatchRecommendations,
                stageResults
        );
    }

    private AgentWorkflowStatus determineWorkflowStatus(
            AgentStageResults results
    ) {
        List<AgentStageStatus> statuses = List.of(
                results.intelligence().status(),
                results.duplicateDetection().status(),
                results.priorityCalculation().status(),
                results.dispatchRecommendation().status()
        );

        long successfulStages = statuses.stream()
                .filter(status -> status == AgentStageStatus.SUCCESS)
                .count();

        if (successfulStages == statuses.size()) {
            return AgentWorkflowStatus.SUCCESS;
        }

        if (successfulStages > 0) {
            return AgentWorkflowStatus.PARTIAL_SUCCESS;
        }

        return AgentWorkflowStatus.FAILED;
    }
}
