
package com.crisisgrid.responder.dto;

import com.crisisgrid.responder.domain.ResponderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateResponderStatusRequest(

        @NotNull(message = "Responder status is required")
        ResponderStatus status

) {}
