
package com.crisisgrid.intelligence.persistence;

import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.repository.IncidentAnalysisRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class JpaIncidentAnalysisRepositoryAdapter
        implements IncidentAnalysisRepository {

    private final SpringDataIncidentAnalysisRepository jpaRepository;

    public JpaIncidentAnalysisRepositoryAdapter(
            SpringDataIncidentAnalysisRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public IncidentAnalysis save(IncidentAnalysis analysis) {

        IncidentAnalysisJpaEntity entity =
                new IncidentAnalysisJpaEntity(
                        analysis.getId(),
                        analysis.getIncidentId(),
                        analysis.getSummary(),
                        analysis.getSuggestedIncidentType(),
                        analysis.getSuggestedSeverity(),
                        analysis.getEstimatedAffectedPeople(),
                        analysis.getSuggestedInfrastructureRisk(),
                        analysis.getReportedFacts(),
                        analysis.getInferredDetails(),
                        analysis.getMissingInformation(),
                        analysis.getConfidenceScore(),
                        analysis.getReasoning(),
                        analysis.getAnalyzedAt()
                );

        IncidentAnalysisJpaEntity savedEntity =
                jpaRepository.save(entity);

        return toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IncidentAnalysis> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentAnalysis> findByIncidentId(UUID incidentId) {
        return jpaRepository.findByIncidentId(incidentId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private IncidentAnalysis toDomain(IncidentAnalysisJpaEntity entity) {
        return IncidentAnalysis.reconstruct(
                entity.getId(),
                entity.getIncidentId(),
                entity.getSummary(),
                entity.getSuggestedIncidentType(),
                entity.getSuggestedSeverity(),
                entity.getEstimatedAffectedPeople(),
                entity.getSuggestedInfrastructureRisk(),
                entity.getReportedFacts(),
                entity.getInferredDetails(),
                entity.getMissingInformation(),
                entity.getConfidenceScore(),
                entity.getReasoning(),
                entity.getAnalyzedAt()
        );
    }
}
