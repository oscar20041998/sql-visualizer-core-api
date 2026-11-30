package com.app.sqlvisualizer_core_api.domain.user.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
    private String token;
    private String accessToken;
    private String refreshToken;
    private long expiresIn;
    private String tokenType;
    private Instant lastLoginAt;
}
