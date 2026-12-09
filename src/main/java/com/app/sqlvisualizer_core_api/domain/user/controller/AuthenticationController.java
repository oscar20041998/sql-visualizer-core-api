package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthAuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RefreshTokenRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegisterRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegistrationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.SignoutRequest;
import com.app.sqlvisualizer_core_api.domain.user.service.AuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService service;
    private final OAuthAuthenticationService oauthAuthenticationService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @RequestBody RegisterRequest request
    ) {
        return new ResponseEntity<>(service.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/oauth")
    public ResponseEntity<AuthenticationResponse> authenticateWithOAuth(
            @Valid @RequestBody OAuthAuthenticationRequest request
    ) {
        return ResponseEntity.ok(oauthAuthenticationService.authenticate(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ResponseEntity.ok(service.refresh(request.refreshToken()));
    }

    @PostMapping("/signout")
    public ResponseEntity<Void> signout(@Valid @RequestBody SignoutRequest request) {
        service.signout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
