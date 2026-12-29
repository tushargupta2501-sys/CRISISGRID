package com.crisisgrid.auth.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder =
            new PasswordEncoderConfig().passwordEncoder();

    @Test
    void shouldHashPasswordAndVerifyCorrectPassword() {

        String rawPassword = "CrisisGrid@123";

        String hashedPassword =
                passwordEncoder.encode(rawPassword);

        assertNotEquals(rawPassword, hashedPassword);

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        hashedPassword
                )
        );

        assertFalse(
                passwordEncoder.matches(
                        "WrongPassword@123",
                        hashedPassword
                )
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String rawPassword = "CrisisGrid@123";

        String firstHash = passwordEncoder.encode(rawPassword);
        String secondHash = passwordEncoder.encode(rawPassword);

        assertNotEquals(firstHash, secondHash);

        assertTrue(passwordEncoder.matches(rawPassword, firstHash));
        assertTrue(passwordEncoder.matches(rawPassword, secondHash));
    }
}