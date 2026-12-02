
package com.crisisgrid.responder.dto;

import com.crisisgrid.responder.domain.ResponderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateResponderRequest(

        @NotBlank(message = "Responder name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Responder type is required")
        ResponderType type,

        @NotBlank(message = "Contact number is required")
        @Pattern(
                regexp = "^[+]?[0-9]{10,15}$",
                message = "Contact number must contain 10 to 15 digits"
        )
        String contactNumber

) {}
