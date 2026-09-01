package com.app.sqlvisualizer_core_api.domain.user.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String displayName;
    private String avatarUrl;
}
