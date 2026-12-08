
package com.crisisgrid.hospital.persistence;

import com.crisisgrid.hospital.domain.Hospital;
import com.crisisgrid.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaHospitalRepositoryAdapter implements HospitalRepository {

    private final SpringDataHospitalRepository jpaRepository;

    public JpaHospitalRepositoryAdapter(
            SpringDataHospitalRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Hospital save(Hospital hospital) {
        HospitalJpaEntity entity = new HospitalJpaEntity(hospital);

        HospitalJpaEntity savedEntity = jpaRepository.save(entity);

        return savedEntity.toDomain();
    }

    @Override
    public Optional<Hospital> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(HospitalJpaEntity::toDomain);
    }

    @Override
    public List<Hospital> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(HospitalJpaEntity::toDomain)
                .toList();
    }
}
