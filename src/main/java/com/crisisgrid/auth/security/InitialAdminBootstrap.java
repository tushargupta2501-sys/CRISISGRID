
package com.crisisgrid.auth.security;

import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Component
public class InitialAdminBootstrap implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(InitialAdminBootstrap.class);

    private final SpringDataUserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    private final boolean enabled;
    private final String adminEmail;
    private final String adminPassword;

    public InitialAdminBootstrap(
            SpringDataUserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${crisisgrid.security.bootstrap-admin.enabled:false}")
            boolean enabled,
            @Value("${crisisgrid.security.bootstrap-admin.email:}")
            String adminEmail,
            @Value("${crisisgrid.security.bootstrap-admin.password:}")
            String adminPassword
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (!enabled) {
            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN bootstrap is enabled but credentials are missing."
            );
        }

        if (adminPassword.length() < 16
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Initial ADMIN password must be at least 16 characters "
                            + "and no more than 72 UTF-8 bytes."
            );
        }

        if (userAccountRepository.existsByRole(UserRole.ADMIN)) {
            logger.warn(
                    "ADMIN bootstrap skipped because an ADMIN account already exists."
            );
            return;
        }

        String normalizedEmail =
                adminEmail.trim().toLowerCase(Locale.ROOT);

        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "ADMIN bootstrap email already belongs to an existing account. "
                            + "Use a different email address."
            );
        }

        Instant now = Instant.now();

        UserAccount adminAccount = new UserAccount(
                UUID.randomUUID(),
                normalizedEmail,
                passwordEncoder.encode(adminPassword),
                UserRole.ADMIN,
                true,
                now,
                now
        );

        userAccountRepository.save(
                new UserAccountJpaEntity(adminAccount)
        );

        logger.info("Initial ADMIN account created successfully.");
    }
}
