
package com.crisisgrid.hospital.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataHospitalRepository
        extends JpaRepository<HospitalJpaEntity, UUID> {

    Optional<HospitalJpaEntity> findByUserAccountId(UUID userAccountId);

    boolean existsByUserAccountId(UUID userAccountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT h
            FROM HospitalJpaEntity h
            WHERE h.id = :id
            """)
    Optional<HospitalJpaEntity> findByIdForUpdate(
            @Param("id") UUID id
    );
}
