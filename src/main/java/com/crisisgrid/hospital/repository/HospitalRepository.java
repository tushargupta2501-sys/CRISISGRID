
package com.crisisgrid.hospital.repository;

import com.crisisgrid.hospital.domain.Hospital;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HospitalRepository {

    Hospital save(Hospital hospital);

    Optional<Hospital> findById(UUID id);

    List<Hospital> findAll();
}
