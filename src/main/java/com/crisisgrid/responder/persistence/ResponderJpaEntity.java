
package com.crisisgrid.responder.persistence;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.domain.ResponderType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "responders")
public class ResponderJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResponderType type;

    @Column(name = "contact_number", nullable = false, length = 16)
    private String contactNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResponderStatus status;

    @Column(name = "user_account_id")
    private UUID userAccountId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ResponderJpaEntity() {
    }

    public ResponderJpaEntity(Responder responder) {
        this.id = responder.getId();
        this.name = responder.getName();
        this.type = responder.getType();
        this.contactNumber = responder.getContactNumber();
        this.status = responder.getStatus();
        this.createdAt = responder.getCreatedAt();
        this.updatedAt = responder.getUpdatedAt();
    }

    public void linkToUserAccount(UUID userAccountId) {
        this.userAccountId = userAccountId;
    }

    public UUID getUserAccountId() {
        return userAccountId;
    }

    public UUID getId() {
        return id;
    }
    public Responder toDomain() {
        return Responder.reconstruct(
                id,
                name,
                type,
                contactNumber,
                status,
                createdAt,
                updatedAt
        );
    }
}
