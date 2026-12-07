
package com.crisisgrid.hospital.service;

import com.crisisgrid.common.exception.ResourceNotFoundException;
import com.crisisgrid.hospital.domain.Hospital;
import com.crisisgrid.hospital.domain.HospitalStatus;
import com.crisisgrid.hospital.dto.CreateHospitalRequest;
import com.crisisgrid.hospital.dto.HospitalResponse;
import com.crisisgrid.hospital.dto.UpdateBedAvailabilityRequest;
import com.crisisgrid.hospital.dto.UpdateHospitalStatusRequest;
import com.crisisgrid.hospital.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    public HospitalService(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    public HospitalResponse registerHospital(CreateHospitalRequest request) {

        validateBedCapacity(
                request.totalBeds(),
                request.availableBeds(),
                request.emergencyBeds(),
                request.availableEmergencyBeds()
        );

        Hospital hospital = Hospital.register(
                request.name(),
                request.address(),
                request.contactNumber(),
                request.latitude(),
                request.longitude(),
                request.totalBeds(),
                request.availableBeds(),
                request.emergencyBeds(),
                request.availableEmergencyBeds()
        );

        if (request.availableBeds() == 0) {
            hospital.updateStatus(HospitalStatus.FULL);
        }

        return new HospitalResponse(hospitalRepository.save(hospital));
    }

    public List<HospitalResponse> getAllHospitals() {
        return hospitalRepository.findAll()
                .stream()
                .map(HospitalResponse::new)
                .toList();
    }

    public HospitalResponse getHospitalById(UUID hospitalId) {
        Hospital hospital = findHospitalOrThrow(hospitalId);
        return new HospitalResponse(hospital);
    }

    public HospitalResponse updateBedAvailability(
            UUID hospitalId,
            UpdateBedAvailabilityRequest request
    ) {
        Hospital hospital = findHospitalOrThrow(hospitalId);

        validateBedCapacity(
                hospital.getTotalBeds(),
                request.availableBeds(),
                hospital.getEmergencyBeds(),
                request.availableEmergencyBeds()
        );

        hospital.updateBedAvailability(
                request.availableBeds(),
                request.availableEmergencyBeds()
        );

        if (hospital.getStatus() != HospitalStatus.TEMPORARILY_UNAVAILABLE) {

            if (request.availableBeds() == 0) {
                hospital.updateStatus(HospitalStatus.FULL);
            } else if (hospital.getStatus() == HospitalStatus.FULL) {
                hospital.updateStatus(HospitalStatus.AVAILABLE);
            }
        }

        return new HospitalResponse(hospitalRepository.save(hospital));
    }

    public HospitalResponse updateHospitalStatus(
            UUID hospitalId,
            UpdateHospitalStatusRequest request
    ) {
        Hospital hospital = findHospitalOrThrow(hospitalId);

        if (request.status() == HospitalStatus.AVAILABLE
                && hospital.getAvailableBeds() == 0) {
            throw new IllegalStateException(
                    "Hospital cannot be marked AVAILABLE when no beds are available."
            );
        }

        if (request.status() == HospitalStatus.FULL
                && hospital.getAvailableBeds() > 0) {
            throw new IllegalStateException(
                    "Hospital cannot be marked FULL while beds are available."
            );
        }

        hospital.updateStatus(request.status());

        return new HospitalResponse(hospitalRepository.save(hospital));
    }

    private Hospital findHospitalOrThrow(UUID hospitalId) {
        return hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hospital not found with ID: " + hospitalId
                ));
    }

    private void validateBedCapacity(
            int totalBeds,
            int availableBeds,
            int emergencyBeds,
            int availableEmergencyBeds
    ) {
        if (availableBeds > totalBeds) {
            throw new IllegalArgumentException(
                    "Available beds cannot exceed total beds."
            );
        }

        if (emergencyBeds > totalBeds) {
            throw new IllegalArgumentException(
                    "Emergency beds cannot exceed total beds."
            );
        }

        if (availableEmergencyBeds > emergencyBeds) {
            throw new IllegalArgumentException(
                    "Available emergency beds cannot exceed emergency beds."
            );
        }

        if (availableEmergencyBeds > availableBeds) {
            throw new IllegalArgumentException(
                    "Available emergency beds cannot exceed available beds."
            );
        }
    }
}
