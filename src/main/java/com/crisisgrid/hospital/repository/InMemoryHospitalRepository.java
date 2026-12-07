
package com.crisisgrid.hospital.repository;

import com.crisisgrid.hospital.domain.Hospital;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryHospitalRepository implements HospitalRepository {

    private final ConcurrentHashMap<UUID, Hospital> hospitals =
            new ConcurrentHashMap<>();

    @Override
    public Hospital save(Hospital hospital) {
        hospitals.put(hospital.getId(), hospital);
        return hospital;
    }

    @Override
    public Optional<Hospital> findById(UUID id) {
        return Optional.ofNullable(hospitals.get(id));
    }

    @Override
    public List<Hospital> findAll() {
        return List.copyOf(hospitals.values());
    }
}
