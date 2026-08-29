package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegisterRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegistrationResponse;
import com.app.sqlvisualizer_core_api.domain.user.service.AuthenticationService;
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

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @RequestBody String refreshToken
    ) {
        return ResponseEntity.ok(service.refresh(refreshToken));
    }
}
