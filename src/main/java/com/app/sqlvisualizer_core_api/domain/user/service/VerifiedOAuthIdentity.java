package com.app.sqlvisualizer_core_api.domain.user.service;

public record VerifiedOAuthIdentity(
        OAuthProvider provider,
        String issuer,
        String subject,
        String email,
        boolean emailVerified,
        String displayName,
        String avatarUrl
) {
}
