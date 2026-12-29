
package com.crisisgrid.auth;

import com.crisisgrid.auth.domain.UserRole;
import com.crisisgrid.auth.repository.SpringDataUserAccountRepository;
import com.crisisgrid.auth.service.UserRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataUserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRegistrationService userRegistrationService;

    @Test
    void shouldRegisterUserThroughPublicApi() throws Exception {

        String email =
                "integration-" + UUID.randomUUID()
                        + "@crisisgrid.com";

        String rawPassword = "CrisisGrid@123";

        String requestBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, rawPassword);

        mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role")
                        .value(UserRole.OPERATOR.name()))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        var savedEntity =
                userAccountRepository.findByEmail(email)
                        .orElseThrow();

        var savedUser = savedEntity.toDomain();

        assertNotEquals(rawPassword, savedUser.getPasswordHash());

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        savedUser.getPasswordHash()
                )
        );

        assertTrue(savedUser.isEnabled());
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        String email =
                "duplicate-" + UUID.randomUUID()
                        + "@crisisgrid.com";

        userRegistrationService.register(
                email,
                "CrisisGrid@123"
        );

        String requestBody = """
                {
                    "email": "%s",
                    "password": "AnotherPassword@123"
                }
                """.formatted(email);

        mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvalidRegistrationRequest() throws Exception {

        String email =
                "invalid-" + UUID.randomUUID()
                        + "@crisisgrid.com";

        String requestBody = """
                {
                    "email": "%s",
                    "password": "short"
                }
                """.formatted(email);

        mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest());
    }
}
