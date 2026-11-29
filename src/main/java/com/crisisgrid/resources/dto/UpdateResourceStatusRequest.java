package com.crisisgrid.resources.dto;

import com.crisisgrid.resources.domain.ResourceStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateResourceStatusRequest(

        @NotNull(message = "Resource status is required")
        ResourceStatus status

) {}