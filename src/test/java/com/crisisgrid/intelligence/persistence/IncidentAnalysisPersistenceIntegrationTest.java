
package com.crisisgrid.intelligence.persistence;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.repository.IncidentAnalysisRepository;
import com.crisisgrid.priority.domain.IncidentSeverity;
import com.crisisgrid.priority.domain.InfrastructureRisk;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(JpaIncidentAnalysisRepositoryAdapter.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class IncidentAnalysisPersistenceIntegrationTest {

    @Autowired
    private IncidentAnalysisRepository analysisRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCommitAndRetrieveIncidentAnalysisFromPostgreSQL() {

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

        UUID analysisId = analysis.getId();

        try {
            // Transaction 1: Save and commit the analysis.
            new TransactionTemplate(transactionManager).execute(status -> {
                analysisRepository.save(analysis);
                return null;
            });

            // Transaction 2: Retrieve the committed record.
            IncidentAnalysis retrieved = new TransactionTemplate(
                    transactionManager
            ).execute(status ->
                    analysisRepository.findById(analysisId)
                            .orElseThrow()
            );

            assertNotNull(retrieved);

            assertEquals(analysisId, retrieved.getId());
            assertEquals(incidentId, retrieved.getIncidentId());
            assertEquals(analysis.getSummary(), retrieved.getSummary());

            assertEquals(
                    IncidentType.FIRE,
                    retrieved.getSuggestedIncidentType()
            );

            assertEquals(
                    IncidentSeverity.EXTREME,
                    retrieved.getSuggestedSeverity()
            );

            assertEquals(
                    4,
                    retrieved.getEstimatedAffectedPeople()
            );

            assertEquals(
                    InfrastructureRisk.HIGH,
                    retrieved.getSuggestedInfrastructureRisk()
            );

            assertEquals(
                    analysis.getReportedFacts(),
                    retrieved.getReportedFacts()
            );

            assertEquals(
                    analysis.getInferredDetails(),
                    retrieved.getInferredDetails()
            );

            assertEquals(
                    analysis.getMissingInformation(),
                    retrieved.getMissingInformation()
            );

            assertEquals(
                    0.92,
                    retrieved.getConfidenceScore(),
                    0.000001
            );

            assertEquals(
                    analysis.getReasoning(),
                    retrieved.getReasoning()
            );

            assertTrue(
                    Duration.between(
                            analysis.getAnalyzedAt(),
                            retrieved.getAnalyzedAt()
                    ).abs().toMillis() < 1
            );

            List<IncidentAnalysis> analyses = new TransactionTemplate(
                    transactionManager
            ).execute(status ->
                    analysisRepository.findByIncidentId(incidentId)
            );

            assertNotNull(analyses);
            assertEquals(1, analyses.size());
            assertEquals(analysisId, analyses.get(0).getId());

        } finally {
            // Clean up only this test's record and its collection rows.
            jdbcTemplate.update(
                    "DELETE FROM incident_analysis_reported_facts WHERE analysis_id = ?",
                    analysisId
            );

            jdbcTemplate.update(
                    "DELETE FROM incident_analysis_inferred_details WHERE analysis_id = ?",
                    analysisId
            );

            jdbcTemplate.update(
                    "DELETE FROM incident_analysis_missing_information WHERE analysis_id = ?",
                    analysisId
            );

            jdbcTemplate.update(
                    "DELETE FROM incident_analyses WHERE id = ?",
                    analysisId
            );
        }
    }
}
