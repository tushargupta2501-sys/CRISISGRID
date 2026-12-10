
package com.crisisgrid.duplicate.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataDuplicateAssessmentRepository
        extends JpaRepository<DuplicateAssessmentJpaEntity, UUID> {

    List<DuplicateAssessmentJpaEntity> findByOriginalIncidentIdOrSuspectedDuplicateIncidentId(
            UUID originalIncidentId,
            UUID suspectedDuplicateIncidentId
    );
}
