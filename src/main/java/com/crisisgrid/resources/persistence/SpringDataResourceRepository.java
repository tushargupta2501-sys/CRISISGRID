package com.crisisgrid.resources.persistence;

import com.crisisgrid.resources.domain.ResourceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface SpringDataResourceRepository
        extends JpaRepository<ResourceJpaEntity, UUID> {

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE ResourceJpaEntity r
            SET r.status = :newStatus,
                r.updatedAt = :updatedAt
            WHERE r.id = :id
              AND r.status = :expectedStatus
            """)
    int updateStatusIfCurrent(
            @Param("id") UUID id,
            @Param("expectedStatus") ResourceStatus expectedStatus,
            @Param("newStatus") ResourceStatus newStatus,
            @Param("updatedAt") Instant updatedAt
    );
}