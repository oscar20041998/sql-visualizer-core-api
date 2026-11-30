package com.app.sqlvisualizer_core_api.domain.user.dto;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    private String id;
    private String username;
    private String email;
    private String displayName;
    private String avatarUrl;
    private Instant lastLoginAt;
    private List<String> linkedProviders;
}
