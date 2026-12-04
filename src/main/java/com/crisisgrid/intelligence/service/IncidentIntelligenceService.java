
package com.crisisgrid.intelligence.service;

import com.crisisgrid.common.exception.IncidentNotFoundException;
import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.dto.IncidentIntelligenceRequest;
import com.crisisgrid.intelligence.dto.IncidentIntelligenceResponse;
import com.crisisgrid.intelligence.exception.IncidentIntelligenceException;
import com.crisisgrid.intelligence.provider.IncidentIntelligenceProvider;
import com.crisisgrid.intelligence.repository.IncidentAnalysisRepository;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class IncidentIntelligenceService {

    private static final Logger log =
            LoggerFactory.getLogger(IncidentIntelligenceService.class);

    private final IncidentIntelligenceProvider intelligenceProvider;
    private final IncidentRepository incidentRepository;
    private final IncidentAnalysisRepository analysisRepository;

    public IncidentIntelligenceService(
            IncidentIntelligenceProvider intelligenceProvider,
            IncidentRepository incidentRepository,
            IncidentAnalysisRepository analysisRepository
    ) {
        this.intelligenceProvider = intelligenceProvider;
        this.incidentRepository = incidentRepository;
        this.analysisRepository = analysisRepository;
    }

    public IncidentAnalysis analyzeIncident(UUID incidentId) {

        // Step 1: Retrieve the original incident
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "Incident not found with ID: " + incidentId
                ));

        // Step 2: Send the original description to Gemini
        IncidentIntelligenceRequest request =
                new IncidentIntelligenceRequest(incident.getDescription());

        IncidentIntelligenceResponse response;

        try {
            response = intelligenceProvider.analyzeIncident(request);
        } catch (Exception exception) {

            // Log the original exception for debugging
            log.error(
                    "AI provider failed while analyzing incident {}",
                    incidentId,
                    exception
            );

            throw new IncidentIntelligenceException(
                    "AI incident analysis is currently unavailable.",
                    exception
            );
        }

        // Step 3: Validate the AI response
        validateResponse(response);

        // Step 4: Convert AI response into a domain object
        IncidentAnalysis analysis = new IncidentAnalysis(
                incident.getId(),
                response.summary(),
                response.suggestedIncidentType(),
                response.suggestedSeverity(),
                response.estimatedAffectedPeople(),
                response.suggestedInfrastructureRisk(),
                response.reportedFacts(),
                response.inferredDetails(),
                response.missingInformation(),
                response.confidenceScore(),
                response.reasoning()
        );

        // Step 5: Store the analysis
        return analysisRepository.save(analysis);
    }

    private void validateResponse(IncidentIntelligenceResponse response) {

        if (response == null) {
            throw new IncidentIntelligenceException(
                    "AI provider returned an empty response."
            );
        }

        if (response.summary() == null || response.summary().isBlank()) {
            throw new IncidentIntelligenceException(
                    "AI response contains no incident summary."
            );
        }

        if (response.suggestedIncidentType() == null
                || response.suggestedSeverity() == null
                || response.suggestedInfrastructureRisk() == null) {
            throw new IncidentIntelligenceException(
                    "AI response contains incomplete incident classification."
            );
        }

        if (response.estimatedAffectedPeople() != null
                && response.estimatedAffectedPeople() < 0) {
            throw new IncidentIntelligenceException(
                    "AI returned an invalid affected people estimate."
            );
        }

        if (!Double.isFinite(response.confidenceScore())
                || response.confidenceScore() < 0.0
                || response.confidenceScore() > 1.0) {
            throw new IncidentIntelligenceException(
                    "AI returned an invalid confidence score."
            );
        }

        if (response.reportedFacts() == null
                || response.inferredDetails() == null
                || response.missingInformation() == null) {
            throw new IncidentIntelligenceException(
                    "AI response contains incomplete analysis details."
            );
        }

        if (response.reasoning() == null || response.reasoning().isBlank()) {
            throw new IncidentIntelligenceException(
                    "AI response contains no reasoning."
            );
        }
    }
}
