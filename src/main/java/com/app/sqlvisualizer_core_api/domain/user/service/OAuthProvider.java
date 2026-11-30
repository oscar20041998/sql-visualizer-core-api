package com.app.sqlvisualizer_core_api.domain.user.service;

import java.util.Locale;

public enum OAuthProvider {
    GOOGLE,
    MICROSOFT;

    public static OAuthProvider fromRequest(String provider) {
        try {
            return valueOf(provider.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new OAuthAuthenticationException(
                    400,
                    "UNSUPPORTED_PROVIDER",
                    "Only Google and Microsoft sign-in are supported."
            );
        }
    }

    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }
}
