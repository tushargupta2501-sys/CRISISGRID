
package com.crisisgrid.auth;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import  com.crisisgrid.auth.security.JwtConfig;
import  com.crisisgrid.auth.security.JwtService;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {

        JwtConfig jwtConfig = new JwtConfig(
                Base64.getEncoder()
                        .encodeToString(new byte[32])
        );

        jwtService = new JwtService(
                jwtConfig.jwtEncoder(),
                900000
        );

        jwtDecoder = jwtConfig.jwtDecoder();
    }

    @Test
    void shouldGenerateValidTokenForEnabledUser() {

        UUID userId = UUID.randomUUID();

        UserAccount user = new UserAccount(
                userId,
                "operator@crisisgrid.com",
                "hashed-password",
                UserRole.OPERATOR,
                true,
                Instant.now(),
                Instant.now()
        );

        String token = jwtService.generateToken(user);
        Jwt decodedToken = jwtDecoder.decode(token);

        assertNotNull(token);
        assertEquals(userId.toString(), decodedToken.getSubject());
        assertEquals(
                "operator@crisisgrid.com",
                decodedToken.getClaimAsString("email")
        );
        assertEquals(
                UserRole.OPERATOR.name(),
                decodedToken.getClaimAsString("role")
        );
        assertEquals(
                "https://crisisgrid.local",
                decodedToken.getIssuer().toString()
        );
    }

    @Test
    void shouldSetTokenExpiration() {

        UserAccount user = new UserAccount(
                UUID.randomUUID(),
                "admin@crisisgrid.com",
                "hashed-password",
                UserRole.ADMIN,
                true,
                Instant.now(),
                Instant.now()
        );

        Instant beforeGeneration = Instant.now();

        String token = jwtService.generateToken(user);
        Jwt decodedToken = jwtDecoder.decode(token);

        Instant expiration = decodedToken.getExpiresAt();

        assertNotNull(expiration);
        assertTrue(expiration.isAfter(beforeGeneration.plusSeconds(890)));
        assertTrue(expiration.isBefore(beforeGeneration.plusSeconds(910)));
    }

    @Test
    void shouldNotGenerateTokenForDisabledUser() {

        UserAccount disabledUser = new UserAccount(
                UUID.randomUUID(),
                "disabled@crisisgrid.com",
                "hashed-password",
                UserRole.OPERATOR,
                false,
                Instant.now(),
                Instant.now()
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtService.generateToken(disabledUser)
        );
    }

    @Test
    void shouldNotIncludePasswordHashInToken() {

        UserAccount user = new UserAccount(
                UUID.randomUUID(),
                "operator@crisisgrid.com",
                "super-secret-password-hash",
                UserRole.OPERATOR,
                true,
                Instant.now(),
                Instant.now()
        );

        String token = jwtService.generateToken(user);
        Jwt decodedToken = jwtDecoder.decode(token);

        assertNull(decodedToken.getClaim("password"));
        assertNull(decodedToken.getClaim("passwordHash"));
    }
}
