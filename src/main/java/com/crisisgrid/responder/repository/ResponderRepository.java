
package com.crisisgrid.responder.repository;

import com.crisisgrid.responder.domain.Responder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResponderRepository {

    Responder save(Responder responder);

    Optional<Responder> findById(UUID id);

    List<Responder> findAll();
}
