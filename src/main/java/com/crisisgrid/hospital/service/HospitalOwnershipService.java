package com.crisisgrid.hospital.service;

import com.crisisgrid.hospital.persistence.HospitalJpaEntity;
import com.crisisgrid.hospital.persistence.SpringDataHospitalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class HospitalOwnershipService {

    private final SpringDataHospitalRepository hospitalRepository;

    public HospitalOwnershipService(
            SpringDataHospitalRepository hospitalRepository
    ) {
        this.hospitalRepository = hospitalRepository;
    }

    public void verifyOwnership(UUID hospitalId, UUID userAccountId) {

        HospitalJpaEntity hospital = hospitalRepository
                .findByUserAccountId(userAccountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No hospital is linked to this account."
                ));

        if (!hospital.getId().equals(hospitalId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this hospital."
            );
        }
    }
}