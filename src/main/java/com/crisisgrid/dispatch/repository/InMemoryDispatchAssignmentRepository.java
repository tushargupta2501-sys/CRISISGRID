
package com.crisisgrid.dispatch.repository;

import com.crisisgrid.dispatch.domain.DispatchAssignment;
import com.crisisgrid.dispatch.domain.DispatchStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

@Repository
public class InMemoryDispatchAssignmentRepository
        implements DispatchAssignmentRepository {

    private final Map<UUID, DispatchAssignment> assignments =
            new ConcurrentHashMap<>();

    private final Map<UUID, UUID> activeAssignmentIdsByIncident =
            new ConcurrentHashMap<>();

    @Override
    public DispatchAssignment save(DispatchAssignment assignment) {
        assignments.put(assignment.getId(), assignment);
        return assignment;
    }

    @Override
    public boolean saveIfNoActiveAssignment(
            DispatchAssignment assignment
    ) {
        UUID incidentId = assignment.getIncidentId();

        boolean[] saved = {false};

        activeAssignmentIdsByIncident.compute(incidentId, (id, existingId) -> {

            if (existingId != null) {
                DispatchAssignment existingAssignment =
                        assignments.get(existingId);

                if (existingAssignment != null
                        && isActive(existingAssignment)) {
                    return existingId;
                }
            }

            assignments.put(assignment.getId(), assignment);
            saved[0] = true;

            return assignment.getId();
        });

        return saved[0];
    }

    @Override
    public Optional<DispatchAssignment> findById(UUID id) {
        return Optional.ofNullable(assignments.get(id));
    }

    @Override
    public List<DispatchAssignment> findByIncidentId(UUID incidentId) {
        return assignments.values()
                .stream()
                .filter(assignment ->
                        assignment.getIncidentId().equals(incidentId)
                )
                .toList();
    }

    @Override
    public List<DispatchAssignment> findAll() {
        return List.copyOf(assignments.values());
    }

    @Override
    public boolean updateIfStatus(
            UUID id,
            DispatchStatus expectedStatus,
            Consumer<DispatchAssignment> update
    ) {
        AtomicBoolean updated = new AtomicBoolean(false);

        assignments.computeIfPresent(id, (assignmentId, assignment) -> {

            if (assignment.getStatus() == expectedStatus) {
                update.accept(assignment);
                updated.set(true);
            }

            return assignment;
        });

        return updated.get();
    }

    private boolean isActive(DispatchAssignment assignment) {
        return assignment.getStatus() == DispatchStatus.ASSIGNED
                || assignment.getStatus() == DispatchStatus.DISPATCHED;
    }
}
