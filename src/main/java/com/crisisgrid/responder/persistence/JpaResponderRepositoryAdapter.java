
package com.crisisgrid.responder.persistence;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.repository.ResponderRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaResponderRepositoryAdapter implements ResponderRepository {

    private final SpringDataResponderRepository springDataRepository;

    public JpaResponderRepositoryAdapter(
            SpringDataResponderRepository springDataRepository
    ) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Responder save(Responder responder) {
        ResponderJpaEntity entity = new ResponderJpaEntity(responder);
        return springDataRepository.save(entity).toDomain();
    }

    @Override
    public Optional<Responder> findById(UUID id) {
        return springDataRepository.findById(id)
                .map(ResponderJpaEntity::toDomain);
    }

    @Override
    public List<Responder> findAll() {
        return springDataRepository.findAll()
                .stream()
                .map(ResponderJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public boolean updateStatusIfCurrent(
            UUID id,
            ResponderStatus expectedStatus,
            ResponderStatus newStatus
    ) {
        int updatedRows = springDataRepository.updateStatusIfCurrent(
                id,
                expectedStatus,
                newStatus,
                Instant.now()
        );

        return updatedRows == 1;
    }

    @Override
    @Transactional
    public boolean assignIfAvailable(UUID id) {
        return updateStatusIfCurrent(
                id,
                ResponderStatus.AVAILABLE,
                ResponderStatus.ASSIGNED
        );
    }
}
