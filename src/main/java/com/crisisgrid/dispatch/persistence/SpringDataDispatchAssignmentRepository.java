
package com.crisisgrid.dispatch.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataDispatchAssignmentRepository
        extends JpaRepository<DispatchAssignmentJpaEntity, UUID> {

    List<DispatchAssignmentJpaEntity> findByIncidentId(UUID incidentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT d
            FROM DispatchAssignmentJpaEntity d
            WHERE d.id = :id
            """)
    Optional<DispatchAssignmentJpaEntity> findByIdForUpdate(
            @Param("id") UUID id
    );
}
