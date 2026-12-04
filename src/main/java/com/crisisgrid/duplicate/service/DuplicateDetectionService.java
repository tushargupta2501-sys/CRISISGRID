
package com.crisisgrid.duplicate.service;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.domain.DuplicateStatus;
import com.crisisgrid.duplicate.repository.DuplicateAssessmentRepository;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.repository.IncidentRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class DuplicateDetectionService {

    private static final double TEXT_WEIGHT = 0.50;
    private static final double GEOGRAPHIC_WEIGHT = 0.30;
    private static final double TIME_WEIGHT = 0.20;

    private static final double POSSIBLE_THRESHOLD = 0.40;
    private static final double LIKELY_THRESHOLD = 0.65;

    private static final double MAXIMUM_DISTANCE_KM = 10.0;

    private final IncidentRepository incidentRepository;
    private final DuplicateAssessmentRepository assessmentRepository;
    private final TextSimilarityService textSimilarityService;
    private final GeographicSimilarityService geographicSimilarityService;
    private final TimeSimilarityService timeSimilarityService;

    public DuplicateDetectionService(
            IncidentRepository incidentRepository,
            DuplicateAssessmentRepository assessmentRepository,
            TextSimilarityService textSimilarityService,
            GeographicSimilarityService geographicSimilarityService,
            TimeSimilarityService timeSimilarityService
    ) {
        this.incidentRepository = incidentRepository;
        this.assessmentRepository = assessmentRepository;
        this.textSimilarityService = textSimilarityService;
        this.geographicSimilarityService = geographicSimilarityService;
        this.timeSimilarityService = timeSimilarityService;
    }

    public List<DuplicateAssessment> detectDuplicates(UUID incidentId) {

        // Step 1: Retrieve the original incident
        Incident originalIncident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Incident not found: " + incidentId
                ));

        // Step 2: Check whether coordinates are available
        if (originalIncident.getLatitude() == null
                || originalIncident.getLongitude() == null) {
            return List.of();
        }

        // Step 3: Retrieve all incidents
        List<Incident> allIncidents = incidentRepository.findAll();

        // Step 4: Compare the original incident with other incidents
        List<DuplicateAssessment> assessments = allIncidents.stream()

                // Exclude the original incident
                .filter(candidate ->
                        !candidate.getId().equals(originalIncident.getId())
                )

                // Skip incidents without coordinates
                .filter(candidate ->
                        candidate.getLatitude() != null
                                && candidate.getLongitude() != null
                )

                // Calculate similarity
                .map(candidate ->
                        calculateAssessment(originalIncident, candidate)
                )

                // Remove non-duplicate candidates
                .filter(assessment -> assessment != null)

                // Highest similarity first
                .sorted(
                        Comparator.comparingDouble(
                                DuplicateAssessment::getOverallSimilarity
                        ).reversed()
                )

                .toList();

        // Step 5: Save assessments
        assessments.forEach(assessmentRepository::save);

        return assessments;
    }

    private DuplicateAssessment calculateAssessment(
            Incident original,
            Incident candidate
    ) {

        // Text similarity
        double textScore = textSimilarityService.calculateSimilarity(
                original.getDescription(),
                candidate.getDescription()
        );

        // Geographic similarity
        double distanceKm = geographicSimilarityService.calculateDistance(
                original.getLatitude(),
                original.getLongitude(),
                candidate.getLatitude(),
                candidate.getLongitude()
        );

        double geographicScore =
                geographicSimilarityService.calculateSimilarity(
                        distanceKm,
                        MAXIMUM_DISTANCE_KM
                );

        // Time similarity
        double timeScore = timeSimilarityService.calculateSimilarity(
                original.getCreatedAt(),
                candidate.getCreatedAt()
        );

        // Exclude candidates outside the geographic or time window
        if (geographicScore <= 0.0 || timeScore <= 0.0) {
            return null;
        }

        // Calculate weighted similarity
        double overallScore =
                (textScore * TEXT_WEIGHT)
                        + (geographicScore * GEOGRAPHIC_WEIGHT)
                        + (timeScore * TIME_WEIGHT);

        // Classify duplicate candidate
        DuplicateStatus status;

        if (overallScore >= LIKELY_THRESHOLD) {
            status = DuplicateStatus.LIKELY;
        } else if (overallScore >= POSSIBLE_THRESHOLD) {
            status = DuplicateStatus.POSSIBLE;
        } else {
            return null;
        }

        return new DuplicateAssessment(
                original.getId(),
                candidate.getId(),
                textScore,
                geographicScore,
                timeScore,
                overallScore,
                status
        );
    }
    public List<DuplicateAssessment> getDuplicateAssessments(UUID incidentId) {

        // Verify that the incident exists
        incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Incident not found: " + incidentId
                ));

        // Retrieve previously stored assessments
        return assessmentRepository.findByIncidentId(incidentId);
    }
}
