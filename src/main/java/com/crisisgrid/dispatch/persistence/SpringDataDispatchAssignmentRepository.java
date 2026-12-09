
package com.crisisgrid.dispatch.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataDispatchAssignmentRepository
        extends JpaRepository<DispatchAssignmentJpaEntity, UUID> {

    List<DispatchAssignmentJpaEntity> findByIncidentId(UUID incidentId);
}
