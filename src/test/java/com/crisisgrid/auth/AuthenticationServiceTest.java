
package com.crisisgrid.auth;
import com.crisisgrid.auth.service.AuthenticationService;

import com.crisisgrid.auth.controller.dto.LoginResponse;
import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    private SpringDataUserAccountRepository userAccountRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {

        userAccountRepository =
                mock(SpringDataUserAccountRepository.class);

        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);

        authenticationService = new AuthenticationService(
                userAccountRepository,
                passwordEncoder,
                jwtService,
                900000
        );
    }

    @Test
    void shouldAuthenticateUserWithValidCredentials() {

        UserAccount user = createUser(true);
        UserAccountJpaEntity entity = mock(UserAccountJpaEntity.class);

        when(userAccountRepository.findByEmail(
                "operator@crisisgrid.com"
        )).thenReturn(Optional.of(entity));

        when(entity.toDomain()).thenReturn(user);

        when(passwordEncoder.matches(
                "correct-password",
                "hashed-password"
        )).thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("generated-jwt-token");

        LoginResponse response = authenticationService.authenticate(
                "operator@crisisgrid.com",
                "correct-password"
        );

        assertEquals("generated-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertEquals("operator@crisisgrid.com", response.email());
        assertEquals(UserRole.OPERATOR, response.role());

        verify(jwtService).generateToken(user);
    }

    @Test
    void shouldRejectIncorrectPassword() {

        UserAccount user = createUser(true);
        UserAccountJpaEntity entity = mock(UserAccountJpaEntity.class);

        when(userAccountRepository.findByEmail(
                "operator@crisisgrid.com"
        )).thenReturn(Optional.of(entity));

        when(entity.toDomain()).thenReturn(user);

        when(passwordEncoder.matches(
                "wrong-password",
                "hashed-password"
        )).thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.authenticate(
                        "operator@crisisgrid.com",
                        "wrong-password"
                )
        );

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void shouldRejectUnknownEmail() {

        when(userAccountRepository.findByEmail(
                "unknown@crisisgrid.com"
        )).thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.authenticate(
                        "unknown@crisisgrid.com",
                        "some-password"
                )
        );

        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void shouldRejectDisabledUser() {

        UserAccount user = createUser(false);
        UserAccountJpaEntity entity = mock(UserAccountJpaEntity.class);

        when(userAccountRepository.findByEmail(
                "operator@crisisgrid.com"
        )).thenReturn(Optional.of(entity));

        when(entity.toDomain()).thenReturn(user);

        when(passwordEncoder.matches(
                "correct-password",
                "hashed-password"
        )).thenReturn(true);

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.authenticate(
                        "operator@crisisgrid.com",
                        "correct-password"
                )
        );

        verify(jwtService, never()).generateToken(any());
    }

    private UserAccount createUser(boolean enabled) {

        Instant now = Instant.now();

        return new UserAccount(
                UUID.randomUUID(),
                "operator@crisisgrid.com",
                "hashed-password",
                UserRole.OPERATOR,
                enabled,
                now,
                now
        );
    }
}
