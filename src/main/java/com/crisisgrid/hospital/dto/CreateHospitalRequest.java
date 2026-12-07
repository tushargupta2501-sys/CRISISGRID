
package com.crisisgrid.hospital.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateHospitalRequest(

        @NotBlank(message = "Hospital name is required")
        @Size(max = 150, message = "Hospital name cannot exceed 150 characters")
        String name,

        @NotBlank(message = "Hospital address is required")
        @Size(max = 300, message = "Hospital address cannot exceed 300 characters")
        String address,

        @NotBlank(message = "Contact number is required")
        @Pattern(
                regexp = "^[+]?[0-9]{10,15}$",
                message = "Contact number must contain 10 to 15 digits"
        )
        String contactNumber,

        @NotNull(message = "Latitude is required")
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double longitude,

        @NotNull(message = "Total beds are required")
        @Min(value = 1, message = "Total beds must be at least 1")
        Integer totalBeds,

        @NotNull(message = "Available beds are required")
        @Min(value = 0, message = "Available beds cannot be negative")
        Integer availableBeds,

        @NotNull(message = "Emergency beds are required")
        @Min(value = 0, message = "Emergency beds cannot be negative")
        Integer emergencyBeds,

        @NotNull(message = "Available emergency beds are required")
        @Min(value = 0, message = "Available emergency beds cannot be negative")
        Integer availableEmergencyBeds

) {}
