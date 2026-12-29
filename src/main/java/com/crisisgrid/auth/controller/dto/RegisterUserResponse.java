package com.crisisgrid.auth.controller.dto;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;

import java.time.Instant;
import java.util.UUID;

public record RegisterUserResponse(
        UUID id,
        String email,
        UserRole role,
        boolean enabled,
        Instant createdAt
) {

    public static RegisterUserResponse from(UserAccount userAccount) {

        return new RegisterUserResponse(
                userAccount.getId(),
                userAccount.getEmail(),
                userAccount.getRole(),
                userAccount.isEnabled(),
                userAccount.getCreatedAt()
        );
    }
}