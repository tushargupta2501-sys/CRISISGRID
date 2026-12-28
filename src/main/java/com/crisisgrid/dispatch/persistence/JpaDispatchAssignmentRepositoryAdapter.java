
package com.crisisgrid.dispatch.persistence;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchStatus;
import com.crisisgrid.dispatch.repository.DispatchAssignmentRepository;
import com.crisisgrid.incident.repository.IncidentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Repository
public class JpaDispatchAssignmentRepositoryAdapter
        implements DispatchAssignmentRepository {

    private final SpringDataDispatchAssignmentRepository jpaRepository;
    private final IncidentRepository incidentRepository;

    public JpaDispatchAssignmentRepositoryAdapter(
            SpringDataDispatchAssignmentRepository jpaRepository,
            IncidentRepository incidentRepository
    ) {
        this.jpaRepository = jpaRepository;
        this.incidentRepository = incidentRepository;
    }

    @Override
    public DispatchAssignment save(DispatchAssignment assignment) {
        DispatchAssignmentJpaEntity entity =
                new DispatchAssignmentJpaEntity(assignment);

        return jpaRepository.save(entity).toDomain();
    }

    @Override
    @Transactional
    public boolean saveIfNoActiveAssignment(
            DispatchAssignment assignment
    ) {
        boolean incidentExists = incidentRepository
                .findByIdForUpdate(assignment.getIncidentId())
                .isPresent();

        if (!incidentExists) {
            return false;
        }

        boolean hasActiveAssignment = jpaRepository
                .findByIncidentId(assignment.getIncidentId())
                .stream()
                .anyMatch(entity ->
                        entity.toDomain().getStatus() == DispatchStatus.ASSIGNED
                                || entity.toDomain().getStatus()
                                == DispatchStatus.DISPATCHED
                );

        if (hasActiveAssignment) {
            return false;
        }

        jpaRepository.save(new DispatchAssignmentJpaEntity(assignment));
        return true;
    }

    @Override
    public Optional<DispatchAssignment> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(DispatchAssignmentJpaEntity::toDomain);
    }

    @Override
    public List<DispatchAssignment> findByIncidentId(UUID incidentId) {
        return jpaRepository.findByIncidentId(incidentId)
                .stream()
                .map(DispatchAssignmentJpaEntity::toDomain)
                .toList();
    }

    @Override
    public List<DispatchAssignment> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(DispatchAssignmentJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public boolean updateIfStatus(
            UUID id,
            DispatchStatus expectedStatus,
            Consumer<DispatchAssignment> update
    ) {
        Optional<DispatchAssignmentJpaEntity> optionalEntity =
                jpaRepository.findByIdForUpdate(id);

        if (optionalEntity.isEmpty()) {
            return false;
        }

        DispatchAssignment assignment =
                optionalEntity.get().toDomain();

        if (assignment.getStatus() != expectedStatus) {
            return false;
        }

        update.accept(assignment);

        jpaRepository.save(
                new DispatchAssignmentJpaEntity(assignment)
        );

        return true;
    }
}
