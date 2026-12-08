
package com.crisisgrid.hospital.domain;

import java.time.Instant;
import java.util.UUID;

public class Hospital {

    private final UUID id;
    private final String name;
    private final String address;
    private final String contactNumber;
    private final double latitude;
    private final double longitude;
    private final int totalBeds;
    private final int emergencyBeds;

    private int availableBeds;
    private int availableEmergencyBeds;
    private HospitalStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Hospital(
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
        this.id = id;
        this.name = name;
        this.address = address;
        this.contactNumber = contactNumber;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalBeds = totalBeds;
        this.availableBeds = availableBeds;
        this.emergencyBeds = emergencyBeds;
        this.availableEmergencyBeds = availableEmergencyBeds;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Hospital register(
            String name,
            String address,
            String contactNumber,
            double latitude,
            double longitude,
            int totalBeds,
            int availableBeds,
            int emergencyBeds,
            int availableEmergencyBeds
    ) {
        Instant now = Instant.now();

        return new Hospital(
                UUID.randomUUID(),
                name,
                address,
                contactNumber,
                latitude,
                longitude,
                totalBeds,
                availableBeds,
                emergencyBeds,
                availableEmergencyBeds,
                HospitalStatus.AVAILABLE,
                now,
                now
        );
    }

    public static Hospital reconstruct(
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
        return new Hospital(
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

    public void updateBedAvailability(
            int availableBeds,
            int availableEmergencyBeds
    ) {
        this.availableBeds = availableBeds;
        this.availableEmergencyBeds = availableEmergencyBeds;
        this.updatedAt = Instant.now();
    }

    public void updateStatus(HospitalStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getTotalBeds() {
        return totalBeds;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public int getEmergencyBeds() {
        return emergencyBeds;
    }

    public int getAvailableEmergencyBeds() {
        return availableEmergencyBeds;
    }

    public HospitalStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
