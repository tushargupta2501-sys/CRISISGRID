
package com.crisisgrid.dispatch.repository;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public interface DispatchAssignmentRepository {

    DispatchAssignment save(DispatchAssignment assignment);

    boolean saveIfNoActiveAssignment(DispatchAssignment assignment);

    Optional<DispatchAssignment> findById(UUID id);

    List<DispatchAssignment> findByIncidentId(UUID incidentId);

    List<DispatchAssignment> findAll();

    boolean updateIfStatus(
            UUID id,
            DispatchStatus expectedStatus,
            Consumer<DispatchAssignment> update
    );
}
