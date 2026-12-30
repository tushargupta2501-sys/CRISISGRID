
package com.crisisgrid.responder.persistence;

import com.crisisgrid.responder.domain.ResponderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataResponderRepository
        extends JpaRepository<ResponderJpaEntity, UUID> {

    Optional<ResponderJpaEntity> findByUserAccountId(UUID userAccountId);

    boolean existsByUserAccountId(UUID userAccountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM ResponderJpaEntity r
            WHERE r.id = :id
            """)
    Optional<ResponderJpaEntity> findByIdForUpdate(
            @Param("id") UUID id
    );

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE ResponderJpaEntity r
            SET r.status = :newStatus,
                r.updatedAt = :updatedAt
            WHERE r.id = :id
              AND r.status = :expectedStatus
            """)
    int updateStatusIfCurrent(
            @Param("id") UUID id,
            @Param("expectedStatus") ResponderStatus expectedStatus,
            @Param("newStatus") ResponderStatus newStatus,
            @Param("updatedAt") Instant updatedAt
    );
}
