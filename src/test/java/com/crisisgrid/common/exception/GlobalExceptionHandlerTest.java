
package com.crisisgrid.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/auth/staff");
    }

    @Test
    void dataIntegrityViolationShouldReturn409() {

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Database constraint detail");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(
                        exception,
                        request
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
        assertEquals(
                "The request conflicts with existing data.",
                response.getBody().message()
        );
        assertEquals(
                "/api/v1/auth/staff",
                response.getBody().path()
        );
    }

    @Test
    void illegalArgumentShouldReturn400() {

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleIllegalArgument(
                        new IllegalArgumentException("Invalid input"),
                        request
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid input", response.getBody().message());
    }

    @Test
    void badCredentialsShouldReturn401() {

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleBadCredentials(
                        new BadCredentialsException("Wrong password"),
                        request
                );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Invalid email or password.",
                response.getBody().message()
        );
    }

    @Test
    void unexpectedExceptionShouldReturn500WithoutExposingDetails() {

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleUnexpectedException(
                        new RuntimeException("Sensitive database information"),
                        request
                );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "An unexpected server error occurred",
                response.getBody().message()
        );
    }
}
