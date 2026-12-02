
package com.crisisgrid.responder.dto;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.domain.ResponderType;

import java.time.Instant;
import java.util.UUID;

public record ResponderResponse(
        UUID id,
        String name,
        ResponderType type,
        String contactNumber,
        ResponderStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public ResponderResponse(Responder responder) {
        this(
                responder.getId(),
                responder.getName(),
                responder.getType(),
                responder.getContactNumber(),
                responder.getStatus(),
                responder.getCreatedAt(),
                responder.getUpdatedAt()
        );
    }
}
