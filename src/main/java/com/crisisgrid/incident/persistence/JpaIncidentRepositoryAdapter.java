
package com.crisisgrid.incident.persistence;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import com.crisisgrid.incident.repository.IncidentLockingRepository;
import com.crisisgrid.incident.repository.IncidentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaIncidentRepositoryAdapter
        implements IncidentRepository, IncidentLockingRepository {

    private final SpringDataIncidentRepository jpaRepository;

    public JpaIncidentRepositoryAdapter(
            SpringDataIncidentRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Incident save(Incident incident) {
        IncidentJpaEntity entity = new IncidentJpaEntity(incident);

        IncidentJpaEntity savedEntity = jpaRepository.save(entity);

        return savedEntity.toDomain();
    }

    @Override
    public Optional<Incident> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(IncidentJpaEntity::toDomain);
    }

    @Override
    public List<Incident> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(IncidentJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Optional<Incident> findByIdForUpdate(UUID id) {
        return jpaRepository.findByIdForUpdate(id)
                .map(IncidentJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public boolean updateStatusIfCurrent(
            UUID id,
            IncidentStatus expectedStatus,
            IncidentStatus newStatus
    ) {
        int updatedRows = jpaRepository.updateStatusIfCurrent(
                id,
                expectedStatus,
                newStatus,
                Instant.now()
        );

        return updatedRows == 1;
    }
}
