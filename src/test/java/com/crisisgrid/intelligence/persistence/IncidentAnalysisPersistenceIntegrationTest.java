
package com.crisisgrid.intelligence.persistence;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.repository.IncidentAnalysisRepository;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(JpaIncidentAnalysisRepositoryAdapter.class)
class IncidentAnalysisPersistenceIntegrationTest {

    @Autowired
    private IncidentAnalysisRepository analysisRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveIncidentAnalysisFromPostgreSQL() {

        UUID incidentId = UUID.randomUUID();

        IncidentAnalysis analysis = new IncidentAnalysis(
                incidentId,
                "Major fire reported in a residential building.",
                IncidentType.FIRE,
                IncidentSeverity.EXTREME,
                4,
                InfrastructureRisk.HIGH,
                List.of(
                        "Major fire reported",
                        "Four people may be affected"
                ),
                List.of(
                        "Fire may spread to nearby buildings"
                ),
                List.of(
                        "Exact number of trapped people is unknown"
                ),
                0.92,
                "Extreme severity suggested due to reported fire and possible trapped people."
        );

        // Save analysis
        IncidentAnalysis savedAnalysis =
                analysisRepository.save(analysis);

        // Force SQL execution and clear Hibernate's first-level cache
        entityManager.flush();
        entityManager.clear();

        // Retrieve by analysis ID
        IncidentAnalysis retrievedById = analysisRepository
                .findById(savedAnalysis.getId())
                .orElseThrow();

        // Retrieve by incident ID
        List<IncidentAnalysis> analyses =
                analysisRepository.findByIncidentId(incidentId);

        // Verify persisted fields
        assertEquals(savedAnalysis.getId(), retrievedById.getId());
        assertEquals(incidentId, retrievedById.getIncidentId());

        assertEquals(
                analysis.getSummary(),
                retrievedById.getSummary()
        );

        assertEquals(
                IncidentType.FIRE,
                retrievedById.getSuggestedIncidentType()
        );

        assertEquals(
                IncidentSeverity.EXTREME,
                retrievedById.getSuggestedSeverity()
        );

        assertEquals(
                4,
                retrievedById.getEstimatedAffectedPeople()
        );

        assertEquals(
                InfrastructureRisk.HIGH,
                retrievedById.getSuggestedInfrastructureRisk()
        );

        assertEquals(
                analysis.getReportedFacts(),
                retrievedById.getReportedFacts()
        );

        assertEquals(
                analysis.getInferredDetails(),
                retrievedById.getInferredDetails()
        );

        assertEquals(
                analysis.getMissingInformation(),
                retrievedById.getMissingInformation()
        );

        assertEquals(
                0.92,
                retrievedById.getConfidenceScore(),
                0.000001
        );

        assertEquals(
                analysis.getReasoning(),
                retrievedById.getReasoning()
        );

        assertTrue(
                Duration.between(
                        analysis.getAnalyzedAt(),
                        retrievedById.getAnalyzedAt()
                ).abs().toMillis() < 1
        );

        assertEquals(1, analyses.size());

        assertEquals(
                savedAnalysis.getId(),
                analyses.get(0).getId()
        );
    }
}
