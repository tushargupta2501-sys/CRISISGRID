
package com.crisisgrid.hospital.persistence;

import com.crisisgrid.hospital.domain.Hospital;
import com.crisisgrid.hospital.domain.HospitalStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "hospitals")
public class HospitalJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(nullable = false, length = 16)
    private String contactNumber;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private int totalBeds;

    @Column(nullable = false)
    private int availableBeds;

    @Column(nullable = false)
    private int emergencyBeds;

    @Column(nullable = false)
    private int availableEmergencyBeds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HospitalStatus status;

    @Column(name = "user_account_id")
    private UUID userAccountId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected HospitalJpaEntity() {
    }

    public HospitalJpaEntity(Hospital hospital) {
        this.id = hospital.getId();
        this.name = hospital.getName();
        this.address = hospital.getAddress();
        this.contactNumber = hospital.getContactNumber();
        this.latitude = hospital.getLatitude();
        this.longitude = hospital.getLongitude();
        this.totalBeds = hospital.getTotalBeds();
        this.availableBeds = hospital.getAvailableBeds();
        this.emergencyBeds = hospital.getEmergencyBeds();
        this.availableEmergencyBeds = hospital.getAvailableEmergencyBeds();
        this.status = hospital.getStatus();
        this.createdAt = hospital.getCreatedAt();
        this.updatedAt = hospital.getUpdatedAt();
    }

    public void linkToUserAccount(UUID userAccountId) {
        this.userAccountId = userAccountId;
    }

    public UUID getUserAccountId() {
        return userAccountId;
    }

    public Hospital toDomain() {
        return Hospital.reconstruct(
                id,
                name,
                address,
                contactNumber,
                latitude,
                longitude,
                totalBeds,
                availableBeds,
                emergencyBeds,
                availableEmergencyBeds,
                status,
                createdAt,
                updatedAt
        );
    }

    public UUID getId() {
        return id;
    }
}
