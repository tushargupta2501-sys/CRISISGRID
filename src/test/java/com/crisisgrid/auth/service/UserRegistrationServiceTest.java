
package com.crisisgrid.auth.service;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.auth.security.PasswordEncoderConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserRegistrationServiceTest {

    private SpringDataUserAccountRepository userAccountRepository;
    private PasswordEncoder passwordEncoder;
    private UserRegistrationService registrationService;

    @BeforeEach
    void setUp() {

        userAccountRepository =
                mock(SpringDataUserAccountRepository.class);

        passwordEncoder =
                new PasswordEncoderConfig().passwordEncoder();

        registrationService =
                new UserRegistrationService(
                        userAccountRepository,
                        passwordEncoder
                );
    }

    @Test
    void shouldRegisterUserWithHashedPassword() {

        String email = "operator@crisisgrid.com";
        String rawPassword = "CrisisGrid@123";

        when(userAccountRepository.existsByEmail(email))
                .thenReturn(false);

        when(userAccountRepository.save(any(UserAccountJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserAccount registeredUser =
                registrationService.register(email, rawPassword);

        assertNotNull(registeredUser.getId());
        assertEquals(email, registeredUser.getEmail());
        assertNotEquals(rawPassword, registeredUser.getPasswordHash());

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        registeredUser.getPasswordHash()
                )
        );

        assertEquals(UserRole.OPERATOR, registeredUser.getRole());
        assertTrue(registeredUser.isEnabled());

        verify(userAccountRepository).save(
                any(UserAccountJpaEntity.class)
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {

        String email = "operator@crisisgrid.com";

        when(userAccountRepository.existsByEmail(email))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> registrationService.register(
                        email,
                        "CrisisGrid@123"
                )
        );

        verify(userAccountRepository, never())
                .save(any(UserAccountJpaEntity.class));
    }

    @Test
    void shouldNormalizeEmailBeforeRegistration() {

        String normalizedEmail = "operator@crisisgrid.com";

        when(userAccountRepository.existsByEmail(normalizedEmail))
                .thenReturn(false);

        when(userAccountRepository.save(any(UserAccountJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserAccount registeredUser =
                registrationService.register(
                        "  OPERATOR@CRISISGRID.COM  ",
                        "CrisisGrid@123"
                );

        assertEquals(normalizedEmail, registeredUser.getEmail());

        verify(userAccountRepository)
                .existsByEmail(normalizedEmail);
    }

    @Test
    void shouldAcceptPasswordWithinBcryptByteLimit() {

        String password = "a".repeat(72);

        when(userAccountRepository.existsByEmail(
                "operator@crisisgrid.com"
        )).thenReturn(false);

        when(userAccountRepository.save(any(UserAccountJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserAccount account = registrationService.register(
                "operator@crisisgrid.com",
                password
        );

        assertTrue(
                passwordEncoder.matches(
                        password,
                        account.getPasswordHash()
                )
        );
    }

    @Test
    void shouldRejectPasswordExceedingBcryptByteLimit() {

        String password = "a".repeat(73);

        assertEquals(
                73,
                password.getBytes(StandardCharsets.UTF_8).length
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.register(
                        "operator@crisisgrid.com",
                        password
                )
        );

        verifyNoInteractions(userAccountRepository);
    }

    @Test
    void shouldRejectMultibytePasswordExceedingBcryptByteLimit() {

        String password = "₹".repeat(25);

        assertEquals(
                75,
                password.getBytes(StandardCharsets.UTF_8).length
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.register(
                        "operator@crisisgrid.com",
                        password
                )
        );

        verifyNoInteractions(userAccountRepository);
    }
}
