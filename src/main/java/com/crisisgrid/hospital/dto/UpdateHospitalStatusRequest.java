
package com.crisisgrid.hospital.dto;

import com.crisisgrid.hospital.domain.HospitalStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateHospitalStatusRequest(

        @NotNull(message = "Hospital status is required")
        HospitalStatus status

) {}
