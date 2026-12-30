
package com.crisisgrid.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RoleBasedAuthorizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    private String generateToken(String role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://crisisgrid.local")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .subject(UUID.randomUUID().toString())
                .claim("email", role.toLowerCase() + "@crisisgrid.test")
                .claim("role", role)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    private String bearerToken(String role) {
        return "Bearer " + generateToken(role);
    }

    @Test
    void shouldAllowAdminToReadResources() throws Exception {

        mockMvc.perform(
                        get("/api/v1/resources")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("ADMIN"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowOperatorToReadResources() throws Exception {

        mockMvc.perform(
                        get("/api/v1/resources")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("OPERATOR"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowResponderToReadDispatchAssignment() throws Exception {

        int responseStatus = mockMvc.perform(
                        get("/api/v1/dispatch/" + UUID.randomUUID())
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("RESPONDER"))
                )
                .andReturn()
                .getResponse()
                .getStatus();

        // Assignment may not exist, but authorization must not reject the responder.
        assertNotEquals(403, responseStatus);
    }

    @Test
    void shouldDenyHospitalStaffFromReadingAllHospitals() throws Exception {

        mockMvc.perform(
                        get("/api/v1/hospitals")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("HOSPITAL_STAFF"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyHospitalStaffFromReadingUnlinkedHospital() throws Exception {

        mockMvc.perform(
                        get("/api/v1/hospitals/" + UUID.randomUUID())
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("HOSPITAL_STAFF"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyResponderFromReadingResources() throws Exception {

        mockMvc.perform(
                        get("/api/v1/resources")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("RESPONDER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyHospitalStaffFromReadingResources() throws Exception {

        mockMvc.perform(
                        get("/api/v1/resources")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("HOSPITAL_STAFF"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyResponderFromReadingHospitals() throws Exception {

        mockMvc.perform(
                        get("/api/v1/hospitals")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("RESPONDER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyOperatorFromUpdatingHospitalStatus() throws Exception {

        mockMvc.perform(
                        patch("/api/v1/hospitals/" + UUID.randomUUID() + "/status")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("OPERATOR"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToReachStaffAccountValidation() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/staff")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("ADMIN"))
                                .contentType("application/json")
                                .content("{}")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDenyOperatorFromCreatingStaffAccount() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/staff")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("OPERATOR"))
                                .contentType("application/json")
                                .content("{}")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyResponderFromCreatingStaffAccount() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/staff")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("RESPONDER"))
                                .contentType("application/json")
                                .content("{}")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDenyHospitalStaffFromCreatingStaffAccount() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/staff")
                                .header(HttpHeaders.AUTHORIZATION, bearerToken("HOSPITAL_STAFF"))
                                .contentType("application/json")
                                .content("{}")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectUnauthenticatedStaffAccountCreation() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/staff")
                                .contentType("application/json")
                                .content("{}")
                )
                .andExpect(status().isUnauthorized());
    }
}
