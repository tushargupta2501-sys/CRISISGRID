
package com.crisisgrid.auth.service;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserRegistrationService {

    private static final String DUPLICATE_EMAIL_MESSAGE =
            "An account with this email already exists.";

    private final SpringDataUserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(
            SpringDataUserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserAccount register(String email, String rawPassword) {

        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 UTF-8 bytes."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    DUPLICATE_EMAIL_MESSAGE
            );
        }

        String passwordHash =
                passwordEncoder.encode(rawPassword);

        Instant now = Instant.now();

        UserAccount userAccount = new UserAccount(
                UUID.randomUUID(),
                normalizedEmail,
                passwordHash,
                UserRole.OPERATOR,
                true,
                now,
                now
        );

        UserAccountJpaEntity entity =
                new UserAccountJpaEntity(userAccount);

        try {
            UserAccountJpaEntity savedEntity =
                    userAccountRepository.save(entity);

            return savedEntity.toDomain();

        } catch (DataIntegrityViolationException exception) {

            if (userAccountRepository.existsByEmail(normalizedEmail)) {
                throw new IllegalStateException(
                        DUPLICATE_EMAIL_MESSAGE,
                        exception
                );
            }

            throw exception;
        }
    }
}
