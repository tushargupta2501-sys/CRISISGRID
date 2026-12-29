package com.crisisgrid.auth.service;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserRegistrationService {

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

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "An account with this email already exists."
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

        UserAccountJpaEntity savedEntity =
                userAccountRepository.save(entity);

        return savedEntity.toDomain();
    }
}