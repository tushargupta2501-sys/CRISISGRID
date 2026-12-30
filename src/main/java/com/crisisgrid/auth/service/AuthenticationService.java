
package com.crisisgrid.auth.service;

import com.crisisgrid.auth.controller.dto.LoginResponse;
import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.persistence.UserAccountJpaEntity;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.auth.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthenticationService {

    private static final String DUMMY_PASSWORD =
            "crisisgrid-dummy-password-not-a-real-user";

    private final SpringDataUserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long expirationMs;
    private final String dummyPasswordHash;

    public AuthenticationService(
            SpringDataUserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${crisisgrid.security.jwt.expiration-ms}")
            long expirationMs
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.expirationMs = expirationMs;

        this.dummyPasswordHash =
                passwordEncoder.encode(DUMMY_PASSWORD);
    }

    public LoginResponse authenticate(
            String email,
            String rawPassword
    ) {

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        UserAccountJpaEntity entity =
                userAccountRepository.findByEmail(normalizedEmail)
                        .orElse(null);

        if (entity == null) {

            passwordEncoder.matches(
                    rawPassword,
                    dummyPasswordHash
            );

            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        UserAccount userAccount = entity.toDomain();

        if (!passwordEncoder.matches(
                rawPassword,
                userAccount.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        if (!userAccount.isEnabled()) {
            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        String accessToken =
                jwtService.generateToken(userAccount);

        return new LoginResponse(
                accessToken,
                "Bearer",
                expirationMs / 1000,
                userAccount.getEmail(),
                userAccount.getRole()
        );
    }
}
