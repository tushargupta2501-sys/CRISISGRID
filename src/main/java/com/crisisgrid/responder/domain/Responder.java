
package com.crisisgrid.responder.domain;

import java.time.Instant;
import java.util.UUID;

public class Responder {

    private final UUID id;
    private final String name;
    private final ResponderType type;
    private final String contactNumber;

    private ResponderStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Responder(
            UUID id,
            String name,
            ResponderType type,
            String contactNumber,
            ResponderStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.contactNumber = contactNumber;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Responder register(
            String name,
            ResponderType type,
            String contactNumber
    ) {
        Instant now = Instant.now();

        return new Responder(
                UUID.randomUUID(),
                name,
                type,
                contactNumber,
                ResponderStatus.AVAILABLE,
                now,
                now
        );
    }

    public static Responder reconstruct(
            UUID id,
            String name,
            ResponderType type,
            String contactNumber,
            ResponderStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Responder(
                id,
                name,
                type,
                contactNumber,
                status,
                createdAt,
                updatedAt
        );
    }

    public void updateStatus(ResponderStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ResponderType getType() {
        return type;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public ResponderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
