
package com.crisisgrid.hospital.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateBedAvailabilityRequest(

        @NotNull(message = "Available beds are required")
        @Min(value = 0, message = "Available beds cannot be negative")
        Integer availableBeds,

        @NotNull(message = "Available emergency beds are required")
        @Min(value = 0, message = "Available emergency beds cannot be negative")
        Integer availableEmergencyBeds

) {}
