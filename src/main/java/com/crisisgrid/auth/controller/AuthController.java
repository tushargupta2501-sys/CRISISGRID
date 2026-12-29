
package com.crisisgrid.auth.controller;

import com.crisisgrid.auth.controller.dto.LoginRequest;
import com.crisisgrid.auth.controller.dto.LoginResponse;
import com.crisisgrid.auth.controller.dto.RegisterUserRequest;
import com.crisisgrid.auth.controller.dto.RegisterUserResponse;
import com.crisisgrid.auth.domain.UserAccount;
import com.crisisgrid.auth.service.AuthenticationService;
import com.crisisgrid.auth.service.UserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRegistrationService userRegistrationService;
    private final AuthenticationService authenticationService;

    public AuthController(
            UserRegistrationService userRegistrationService,
            AuthenticationService authenticationService
    ) {
        this.userRegistrationService = userRegistrationService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(
            @Valid @RequestBody RegisterUserRequest request
    ) {

        UserAccount registeredUser =
                userRegistrationService.register(
                        request.email(),
                        request.password()
                );

        RegisterUserResponse response =
                RegisterUserResponse.from(registeredUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResponse response =
                authenticationService.authenticate(
                        request.email(),
                        request.password()
                );

        return ResponseEntity.ok(response);
    }
}
