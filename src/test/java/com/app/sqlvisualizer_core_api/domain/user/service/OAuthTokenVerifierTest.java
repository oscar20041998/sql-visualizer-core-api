package com.app.sqlvisualizer_core_api.domain.user.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OAuthTokenVerifierTest {

    @Test
    void rejectsUnsupportedProvider() {
        OAuthTokenVerifier verifier = new OAuthTokenVerifier("google-client", "microsoft-client");

        OAuthAuthenticationException exception = assertThrows(
                OAuthAuthenticationException.class,
                () -> verifier.verify("facebook", "token")
        );

        assertEquals(400, exception.getStatus());
        assertEquals("UNSUPPORTED_PROVIDER", exception.getCode());
    }

    @Test
    void reportsMissingProviderConfiguration() {
        OAuthTokenVerifier verifier = new OAuthTokenVerifier("", "");

        OAuthAuthenticationException exception = assertThrows(
                OAuthAuthenticationException.class,
                () -> verifier.verify("google", "token")
        );

        assertEquals(503, exception.getStatus());
        assertEquals("OAUTH_PROVIDER_NOT_CONFIGURED", exception.getCode());
    }

    @Test
    void rejectsMalformedIdToken() {
        OAuthTokenVerifier verifier = new OAuthTokenVerifier("google-client", "microsoft-client");

        OAuthAuthenticationException exception = assertThrows(
                OAuthAuthenticationException.class,
                () -> verifier.verify("google", "not-a-jwt")
        );

        assertEquals(401, exception.getStatus());
        assertEquals("INVALID_OAUTH_TOKEN", exception.getCode());
    }
}
