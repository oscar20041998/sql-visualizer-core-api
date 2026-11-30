package com.app.sqlvisualizer_core_api.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OAuthAuthenticationRequest {

    @NotBlank
    private String provider;

    @NotBlank
    @Size(max = 8192)
    private String idToken;
}
