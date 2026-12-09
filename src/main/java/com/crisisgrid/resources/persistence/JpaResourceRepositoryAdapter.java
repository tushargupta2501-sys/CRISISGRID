
package com.crisisgrid.resources.persistence;

import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.repository.ResourceRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaResourceRepositoryAdapter implements ResourceRepository {

    private final SpringDataResourceRepository jpaRepository;

    public JpaResourceRepositoryAdapter(
            SpringDataResourceRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Resource save(Resource resource) {
        ResourceJpaEntity entity = new ResourceJpaEntity(resource);
        ResourceJpaEntity savedEntity = jpaRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Resource> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(ResourceJpaEntity::toDomain);
    }

    @Override
    public List<Resource> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(ResourceJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public boolean reserveIfAvailable(UUID id) {
        return updateStatusIfCurrent(
                id,
                ResourceStatus.AVAILABLE,
                ResourceStatus.RESERVED
        );
    }

    @Override
    @Transactional
    public boolean updateStatusIfCurrent(
            UUID id,
            ResourceStatus expectedStatus,
            ResourceStatus newStatus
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
