
package com.crisisgrid.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtTokenSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    private String generateToken(
            String role,
            Instant expiresAt
    ) {
        Instant now = Instant.now();

        Instant issuedAt = expiresAt.isBefore(now)
                ? expiresAt.minusSeconds(300)
                : now;

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://crisisgrid.local")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(UUID.randomUUID().toString())
                .claim("email", "security-test@crisisgrid.test")
                .claim("role", role)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    private String bearerToken(String token) {
        return "Bearer " + token;
    }

    @Test
    void requestWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(
                get("/api/v1/resources")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void malformedTokenShouldReturn401() throws Exception {
        mockMvc.perform(
                get("/api/v1/resources")
                        .header(
                                "Authorization",
                                "Bearer invalid.token.value"
                        )
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenShouldReturn401() throws Exception {

        String token = generateToken(
                "ADMIN",
                Instant.now().minusSeconds(60)
        );

        mockMvc.perform(
                get("/api/v1/resources")
                        .header(
                                "Authorization",
                                bearerToken(token)
                        )
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithWrongSecretShouldReturn401()
            throws Exception {

        byte[] wrongSecretBytes = new byte[32];

        for (int i = 0; i < wrongSecretBytes.length; i++) {
            wrongSecretBytes[i] = (byte) (i + 1);
        }

        SecretKey wrongSecret = new SecretKeySpec(
                wrongSecretBytes,
                "HmacSHA256"
        );

        JwtEncoder wrongEncoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(wrongSecret)
        );

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://crisisgrid.local")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .subject(UUID.randomUUID().toString())
                .claim("email", "security-test@crisisgrid.test")
                .claim("role", "ADMIN")
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = wrongEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        mockMvc.perform(
                get("/api/v1/resources")
                        .header(
                                "Authorization",
                                bearerToken(token)
                        )
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenWithInsufficientRoleShouldReturn403()
            throws Exception {

        String token = generateToken(
                "HOSPITAL_STAFF",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(
                get("/api/v1/resources")
                        .header(
                                "Authorization",
                                bearerToken(token)
                        )
        ).andExpect(status().isForbidden());
    }

    @Test
    void tokenWithWrongIssuerShouldReturn401() throws Exception {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://untrusted-issuer.example")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .subject(UUID.randomUUID().toString())
                .claim("email", "security-test@crisisgrid.test")
                .claim("role", "ADMIN")
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        mockMvc.perform(
                get("/api/v1/resources")
                        .header(
                                "Authorization",
                                bearerToken(token)
                        )
        ).andExpect(status().isUnauthorized());
    }

}
