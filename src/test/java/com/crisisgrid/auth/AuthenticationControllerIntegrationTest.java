
package com.crisisgrid.auth;

import com.crisisgrid.auth.service.UserRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRegistrationService userRegistrationService;

    @Test
    void shouldLoginUserAndReturnJwtToken() throws Exception {

        String email =
                "login-" + UUID.randomUUID() + "@crisisgrid.com";

        String password = "CorrectPassword123!";

        userRegistrationService.register(email, password);

        String requestBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("OPERATOR"));
    }

    @Test
    void shouldReturnUnauthorizedForUnknownEmail() throws Exception {

        String email =
                "unknown-" + UUID.randomUUID() + "@crisisgrid.com";

        String requestBody = """
                {
                    "email": "%s",
                    "password": "SomePassword123!"
                }
                """.formatted(email);

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password."));
    }

    @Test
    void shouldReturnUnauthorizedForIncorrectPassword() throws Exception {

        String email =
                "wrong-password-" + UUID.randomUUID()
                        + "@crisisgrid.com";

        userRegistrationService.register(
                email,
                "CorrectPassword123!"
        );

        String requestBody = """
                {
                    "email": "%s",
                    "password": "WrongPassword123!"
                }
                """.formatted(email);

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password."));
    }
}
