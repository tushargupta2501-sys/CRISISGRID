
package com.crisisgrid.responder.repository;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Repository
public class InMemoryResponderRepository implements ResponderRepository {

    private final Map<UUID, Responder> responders = new ConcurrentHashMap<>();

    @Override
    public Responder save(Responder responder) {
        responders.put(responder.getId(), responder);
        return responder;
    }

    @Override
    public Optional<Responder> findById(UUID id) {
        return Optional.ofNullable(responders.get(id));
    }

    @Override
    public List<Responder> findAll() {
        return List.copyOf(responders.values());
    }

    @Override
    public boolean assignIfAvailable(UUID id) {
        return updateStatusIfCurrent(
                id,
                ResponderStatus.AVAILABLE,
                ResponderStatus.ASSIGNED
        );
    }

    @Override
    public boolean updateStatusIfCurrent(
            UUID id,
            ResponderStatus expectedStatus,
            ResponderStatus newStatus
    ) {
        AtomicBoolean updated = new AtomicBoolean(false);

        responders.computeIfPresent(id, (responderId, responder) -> {

            if (responder.getStatus() == expectedStatus) {
                responder.updateStatus(newStatus);
                updated.set(true);
            }

            return responder;
        });

        return updated.get();
    }
}
