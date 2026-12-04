package com.crisisgrid.duplicate.repository;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DuplicateAssessmentRepository {

    DuplicateAssessment save(DuplicateAssessment assessment);

    Optional<DuplicateAssessment> findById(UUID id);

    List<DuplicateAssessment> findByIncidentId(UUID incidentId);
}