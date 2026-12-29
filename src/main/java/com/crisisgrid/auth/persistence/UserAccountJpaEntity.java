
package com.crisisgrid.auth.persistence;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_accounts")
public class UserAccountJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserRole role;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserAccountJpaEntity() {
    }

    public UserAccountJpaEntity(UserAccount userAccount) {
        this.id = userAccount.getId();
        this.email = userAccount.getEmail();
        this.passwordHash = userAccount.getPasswordHash();
        this.role = userAccount.getRole();
        this.enabled = userAccount.isEnabled();
        this.createdAt = userAccount.getCreatedAt();
        this.updatedAt = userAccount.getUpdatedAt();
    }

    public UserAccount toDomain() {
        return new UserAccount(
                id,
                email,
                passwordHash,
                role,
                enabled,
                createdAt,
                updatedAt
        );
    }
}
