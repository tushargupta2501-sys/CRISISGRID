
package com.crisisgrid.incident.dto;

import com.crisisgrid.incident.domain.IncidentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


//A record is a concise way to create an immutable data carrier.
public record CreateIncidentRequest(

        @NotBlank(message = "Incident description is required")
        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Incident type is required")
        IncidentType type,

        @Min(value = 1, message = "At least one person must be affected")
        int peopleAffected,

        @DecimalMin(value = "-90.0", message = "Latitude cannot be below -90")
        @DecimalMax(value = "90.0", message = "Latitude cannot exceed 90")
        double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude cannot be below -180")
        @DecimalMax(value = "180.0", message = "Longitude cannot exceed 180")
        double longitude

) {
}
