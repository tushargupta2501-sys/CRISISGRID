package com.crisisgrid.resources.dto;

import com.crisisgrid.resources.domain.ResourceType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateResourceRequest(

        @NotBlank(message = "Resource name is required")
        @Size(max = 100, message = "Resource name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Resource type is required")
        ResourceType type,

        @DecimalMin(value = "-90.0", message = "Latitude cannot be below -90")
        @DecimalMax(value = "90.0", message = "Latitude cannot exceed 90")
        double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude cannot be below -180")
        @DecimalMax(value = "180.0", message = "Longitude cannot exceed 180")
        double longitude

) {}