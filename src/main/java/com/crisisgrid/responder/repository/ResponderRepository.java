
package com.crisisgrid.responder.repository;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResponderRepository {

    Responder save(Responder responder);

    Optional<Responder> findById(UUID id);

    List<Responder> findAll();

    boolean updateStatusIfCurrent(
            UUID id,
            ResponderStatus expectedStatus,
            ResponderStatus newStatus
    );

    boolean assignIfAvailable(UUID id);
}
