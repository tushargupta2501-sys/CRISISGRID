
package com.crisisgrid.responder.repository;

import com.crisisgrid.responder.domain.Responder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryResponderRepository implements com.crisisgrid.responder.repository.ResponderRepository {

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
}
