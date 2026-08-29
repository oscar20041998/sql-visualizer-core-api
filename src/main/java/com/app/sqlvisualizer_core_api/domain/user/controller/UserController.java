package com.app.sqlvisualizer_core_api.domain.user.controller;

import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(UserProfileDTO.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .build());
    }

    @GetMapping("/settings")
    public ResponseEntity<DashboardSettings> getSettings(@AuthenticationPrincipal User user) {
        // Mocking settings retrieval for now
        return ResponseEntity.ok(DashboardSettings.builder()
                .theme("dark")
                .defaultDialect("postgresql")
                .build());
    }

    @Data
    @lombok.Builder
    public static class UserProfileDTO {
        private String username;
        private String email;
        private String displayName;
        private String avatarUrl;
    }
}
