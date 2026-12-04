package com.crisisgrid.duplicate.repository;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryDuplicateAssessmentRepository
        implements DuplicateAssessmentRepository {

    private final ConcurrentMap<UUID, DuplicateAssessment> assessments =
            new ConcurrentHashMap<>();

    @Override
    public DuplicateAssessment save(DuplicateAssessment assessment) {
        assessments.put(assessment.getId(), assessment);
        return assessment;
    }

    @Override
    public Optional<DuplicateAssessment> findById(UUID id) {
        return Optional.ofNullable(assessments.get(id));
    }

    @Override
    public List<DuplicateAssessment> findByIncidentId(UUID incidentId) {

        return assessments.values()
                .stream()
                .filter(assessment ->
                        assessment.getOriginalIncidentId().equals(incidentId)
                                || assessment.getSuspectedDuplicateIncidentId()
                                .equals(incidentId)
                )
                .toList();
    }
}