
package com.crisisgrid.incident.persistence;

import com.crisisgrid.incident.domain.IncidentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataIncidentRepository
        extends JpaRepository<IncidentJpaEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i
            FROM IncidentJpaEntity i
            WHERE i.id = :id
            """)
    Optional<IncidentJpaEntity> findByIdForUpdate(
            @Param("id") UUID id
    );

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE IncidentJpaEntity i
            SET i.status = :newStatus,
                i.updatedAt = :updatedAt
            WHERE i.id = :id
              AND i.status = :expectedStatus
            """)
    int updateStatusIfCurrent(
            @Param("id") UUID id,
            @Param("expectedStatus") IncidentStatus expectedStatus,
            @Param("newStatus") IncidentStatus newStatus,
            @Param("updatedAt") Instant updatedAt
    );
}
