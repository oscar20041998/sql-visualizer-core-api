package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.UserProfileDTO;
import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateProfileRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateSettingsRequest;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.UserPreferencesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final UserPreferencesService preferencesService;

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(@AuthenticationPrincipal User user) {
        UserProfileDTO profile = UserProfileDTO.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .build();
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/profile")
    public ResponseEntity<UserProfileDTO> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateProfileRequest request
    ) {
        if (request.getDisplayName() != null && !request.getDisplayName().isBlank()) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        User updated = userRepository.save(user);
        
        UserProfileDTO profile = UserProfileDTO.builder()
                .id(updated.getId().toString())
                .username(updated.getUsername())
                .email(updated.getEmail())
                .displayName(updated.getDisplayName())
                .avatarUrl(updated.getAvatarUrl())
                .build();
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/settings")
    public ResponseEntity<UserSettingsDTO> getSettings(@AuthenticationPrincipal User user) {
        UserSettingsDTO settings = preferencesService.getSettings(user.getId());
        return ResponseEntity.ok(settings);
    }

    @PatchMapping("/settings")
    public ResponseEntity<UserSettingsDTO> updateSettings(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateSettingsRequest request
    ) {
        UserSettingsDTO updated = preferencesService.updateSettings(user.getId(), request);
        return ResponseEntity.ok(updated);
    }
}
