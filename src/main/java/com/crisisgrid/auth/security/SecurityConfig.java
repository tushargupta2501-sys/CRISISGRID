
package com.crisisgrid.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login"
                        ).permitAll()

                        // Staff account provisioning
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/staff"
                        ).hasRole("ADMIN")

                        // Incident management
                        .requestMatchers(
                                "/api/v1/incidents",
                                "/api/v1/incidents/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Dispatch management
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/incidents/*/dispatch"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/dispatch/**"
                        ).hasAnyRole("ADMIN", "OPERATOR", "RESPONDER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/dispatch/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Resource management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/resources",
                                "/api/v1/resources/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        .requestMatchers(
                                "/api/v1/resources",
                                "/api/v1/resources/**"
                        ).hasRole("ADMIN")

                        // Responder management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/responders",
                                "/api/v1/responders/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        .requestMatchers(
                                "/api/v1/responders",
                                "/api/v1/responders/**"
                        ).hasRole("ADMIN")

                        // Hospital management

                        // Only ADMIN and OPERATOR can view all hospitals
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/hospitals"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Individual hospital access
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/hospitals/*"
                        ).hasAnyRole(
                                "ADMIN",
                                "OPERATOR",
                                "HOSPITAL_STAFF"
                        )

                        // Hospital staff can update only their linked hospital.
                        // Ownership is enforced inside HospitalController.
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/hospitals/*/beds",
                                "/api/v1/hospitals/*/status"
                        ).hasAnyRole("ADMIN", "HOSPITAL_STAFF")

                        // Other hospital operations are ADMIN-only.
                        .requestMatchers(
                                "/api/v1/hospitals",
                                "/api/v1/hospitals/**"
                        ).hasRole("ADMIN")

                        // Duplicate detection and review
                        .requestMatchers(
                                "/api/v1/duplicates/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Incident intelligence
                        .requestMatchers(
                                "/api/v1/incidents/*/analyze"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // AI agent workflow
                        .requestMatchers(
                                "/api/v1/agent/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Priority calculation
                        .requestMatchers(
                                "/api/v1/priority/**"
                        ).hasAnyRole("ADMIN", "OPERATOR")

                        // Deny everything not explicitly configured
                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            String role = jwt.getClaimAsString("role");

            if (role == null) {
                return List.of();
            }

            return switch (role) {
                case "ADMIN", "OPERATOR", "RESPONDER", "HOSPITAL_STAFF" ->
                        List.of(
                                new SimpleGrantedAuthority("ROLE_" + role)
                        );

                default -> List.of();
            };
        });

        return converter;
    }
}
