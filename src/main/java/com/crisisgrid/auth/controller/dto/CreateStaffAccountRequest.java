
package com.crisisgrid.auth.controller.dto;

import com.crisisgrid.auth.domain.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateStaffAccountRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 320, message = "Email is too long")
        String email,

        @NotBlank(message = "Password is required")
        @Size(
                min = 12,
                max = 128,
                message = "Password must be between 12 and 128 characters"
        )
        String password,

        @NotNull(message = "Staff role is required")
        UserRole role,

        @NotNull(message = "Staff record ID is required")
        UUID staffRecordId

) {
}
