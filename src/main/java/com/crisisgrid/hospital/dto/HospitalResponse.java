
package com.crisisgrid.hospital.dto;

import com.crisisgrid.hospital.domain.Hospital;
import com.crisisgrid.hospital.domain.HospitalStatus;

import java.time.Instant;
import java.util.UUID;

public record HospitalResponse(
        UUID id,
        String name,
        String address,
        String contactNumber,
        double latitude,
        double longitude,
        int totalBeds,
        int availableBeds,
        int emergencyBeds,
        int availableEmergencyBeds,
        HospitalStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public HospitalResponse(Hospital hospital) {
        this(
                hospital.getId(),
                hospital.getName(),
                hospital.getAddress(),
                hospital.getContactNumber(),
                hospital.getLatitude(),
                hospital.getLongitude(),
                hospital.getTotalBeds(),
                hospital.getAvailableBeds(),
                hospital.getEmergencyBeds(),
                hospital.getAvailableEmergencyBeds(),
                hospital.getStatus(),
                hospital.getCreatedAt(),
                hospital.getUpdatedAt()
        );
    }
}
