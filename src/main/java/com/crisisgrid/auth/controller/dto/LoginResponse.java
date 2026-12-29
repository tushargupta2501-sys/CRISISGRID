
package com.crisisgrid.auth.controller.dto;

import com.crisisgrid.auth.domain.UserRole;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        UserRole role
) {
}
