package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.dto.UserProfileDTO;
import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthAuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthIdentityLinkResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateProfileRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateSettingsRequest;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.AuthIdentityRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.UserPreferencesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final AuthIdentityRepository authIdentityRepository;
    private final UserPreferencesService preferencesService;
    private final OAuthAuthenticationService oauthAuthenticationService;

    @PostMapping("/auth-identities")
    public ResponseEntity<OAuthIdentityLinkResponse> linkAuthIdentity(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody OAuthAuthenticationRequest request
    ) {
        return ResponseEntity.ok(oauthAuthenticationService.linkIdentity(user, request));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(toProfileDTO(user));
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
        return ResponseEntity.ok(toProfileDTO(updated));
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

    private UserProfileDTO toProfileDTO(User user) {
        return UserProfileDTO.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .lastLoginAt(user.getLastLoginAt())
                .linkedProviders(authIdentityRepository.findLinkedProvidersByUserId(user.getId()))
                .build();
    }
}
