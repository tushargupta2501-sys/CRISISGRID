package com.crisisgrid.intelligence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IncidentIntelligenceRequest(

        @NotBlank(message = "Incident description is required")
        @Size(
                min = 10,
                max = 5000,
                message = "Incident description must contain 10 to 5000 characters"
        )
        String description

) {}