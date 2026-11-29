package com.crisisgrid.resources.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

public record UpdateResourceLocationRequest(

        @DecimalMin(value = "-90.0", message = "Latitude cannot be below -90")
        @DecimalMax(value = "90.0", message = "Latitude cannot exceed 90")
        double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude cannot be below -180")
        @DecimalMax(value = "180.0", message = "Longitude cannot exceed 180")
        double longitude

) {}