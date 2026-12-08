
package com.crisisgrid.hospital.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataHospitalRepository
        extends JpaRepository<HospitalJpaEntity, UUID> {
}
