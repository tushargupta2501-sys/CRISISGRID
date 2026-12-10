
package com.crisisgrid.duplicate.persistence;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.repository.DuplicateAssessmentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class JpaDuplicateAssessmentRepositoryAdapter
        implements DuplicateAssessmentRepository {

    private final SpringDataDuplicateAssessmentRepository jpaRepository;

    public JpaDuplicateAssessmentRepositoryAdapter(
            SpringDataDuplicateAssessmentRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public DuplicateAssessment save(DuplicateAssessment assessment) {

        DuplicateAssessmentJpaEntity entity =
                new DuplicateAssessmentJpaEntity(
                        assessment.getId(),
                        assessment.getOriginalIncidentId(),
                        assessment.getSuspectedDuplicateIncidentId(),
                        assessment.getTextSimilarity(),
                        assessment.getGeographicSimilarity(),
                        assessment.getTimeSimilarity(),
                        assessment.getOverallSimilarity(),
                        assessment.getStatus(),
                        assessment.getAssessedAt(),
                        assessment.getReviewedAt()
                );

        DuplicateAssessmentJpaEntity savedEntity =
                jpaRepository.save(entity);

        return toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DuplicateAssessment> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DuplicateAssessment> findByIncidentId(UUID incidentId) {

        return jpaRepository
                .findByOriginalIncidentIdOrSuspectedDuplicateIncidentId(
                        incidentId,
                        incidentId
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private DuplicateAssessment toDomain(
            DuplicateAssessmentJpaEntity entity
    ) {
        return DuplicateAssessment.reconstruct(
                entity.getId(),
                entity.getOriginalIncidentId(),
                entity.getSuspectedDuplicateIncidentId(),
                entity.getTextSimilarity(),
                entity.getGeographicSimilarity(),
                entity.getTimeSimilarity(),
                entity.getOverallSimilarity(),
                entity.getStatus(),
                entity.getAssessedAt(),
                entity.getReviewedAt()
        );
    }
}
