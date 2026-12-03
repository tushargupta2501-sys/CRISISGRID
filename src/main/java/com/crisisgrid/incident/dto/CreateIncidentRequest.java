
package com.crisisgrid.incident.dto;

import com.crisisgrid.incident.domain.IncidentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(

        @NotBlank(message = "Incident description is required")
        @Size(
                min = 10,
                max = 5000,
                message = "Description must contain 10 to 5000 characters"
        )
        String description,

        // Optional: the reporter may not know the incident category.
        IncidentType type,

        // Optional: the exact number of affected people may be unknown.
        @Min(value = 0, message = "Affected people cannot be negative")
        Integer peopleAffected,

        // Optional: location may not be available during reporting.
        @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
        @DecimalMax(value = "90.0", message = "Latitude must not exceed 90")
        Double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
        @DecimalMax(value = "180.0", message = "Longitude must not exceed 180")
        Double longitude

) {}
