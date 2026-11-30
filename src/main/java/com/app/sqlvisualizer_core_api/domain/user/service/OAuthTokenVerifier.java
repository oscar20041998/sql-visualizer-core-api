package com.app.sqlvisualizer_core_api.domain.user.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OAuthTokenVerifier {

    private static final String GOOGLE_JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs";
    private static final String MICROSOFT_JWK_SET_URI =
            "https://login.microsoftonline.com/common/discovery/v2.0/keys";

    private final String googleClientId;
    private final String microsoftClientId;
    private final Map<OAuthProvider, JwtDecoder> decoders = new ConcurrentHashMap<>();

    public OAuthTokenVerifier(
            @Value("${oauth.google.client-id:${OAUTH_GOOGLE_CLIENT_ID:}}") String googleClientId,
            @Value("${oauth.microsoft.client-id:${OAUTH_MICROSOFT_CLIENT_ID:}}") String microsoftClientId
    ) {
        this.googleClientId = googleClientId;
        this.microsoftClientId = microsoftClientId;
    }

    public VerifiedOAuthIdentity verify(String providerName, String idToken) {
        OAuthProvider provider = OAuthProvider.fromRequest(providerName);
        String clientId = clientIdFor(provider);
        Jwt jwt;
        try {
            jwt = decoders.computeIfAbsent(provider, key -> createDecoder(key, clientId)).decode(idToken);
        } catch (BadJwtException exception) {
            throw invalidToken();
        } catch (JwtException exception) {
            throw new OAuthAuthenticationException(
                    503,
                    "OAUTH_PROVIDER_UNAVAILABLE",
                    "The provider could not verify the sign-in token right now."
            );
        }

        String subject = jwt.getSubject();
        String issuer = jwt.getIssuer() == null ? null : jwt.getIssuer().toString();
        if (subject == null || subject.isBlank() || issuer == null || issuer.isBlank()) {
            throw invalidToken();
        }

        String email = jwt.getClaimAsString("email");
        if ((email == null || email.isBlank()) && provider == OAuthProvider.MICROSOFT) {
            email = jwt.getClaimAsString("preferred_username");
        }
        if (email == null || email.isBlank()) {
            throw new OAuthAuthenticationException(
                    422,
                    "OAUTH_EMAIL_REQUIRED",
                    "The provider did not return an email address."
            );
        }

        boolean emailVerified = Boolean.TRUE.equals(jwt.getClaim("email_verified"));
        if (provider == OAuthProvider.GOOGLE && !emailVerified) {
            throw invalidToken();
        }

        return new VerifiedOAuthIdentity(
                provider,
                issuer,
                subject,
                email,
                emailVerified,
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("picture")
        );
    }

    private String clientIdFor(OAuthProvider provider) {
        String clientId = provider == OAuthProvider.GOOGLE ? googleClientId : microsoftClientId;
        if (clientId == null || clientId.isBlank()) {
            throw new OAuthAuthenticationException(
                    503,
                    "OAUTH_PROVIDER_NOT_CONFIGURED",
                    "OAuth sign-in is not configured for this provider."
            );
        }
        return clientId;
    }

    private JwtDecoder createDecoder(OAuthProvider provider, String clientId) {
        String jwkSetUri = provider == OAuthProvider.GOOGLE
                ? GOOGLE_JWK_SET_URI
                : MICROSOFT_JWK_SET_URI;
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        OAuth2TokenValidator<Jwt> validator = jwt -> {
            OAuth2TokenValidatorResult defaults = JwtValidators.createDefault().validate(jwt);
            if (defaults.hasErrors()) {
                return defaults;
            }
            String authorizedParty = jwt.getClaimAsString("azp");
            boolean audienceValid = jwt.getAudience().contains(clientId)
                    && (authorizedParty == null || authorizedParty.equals(clientId))
                    && (jwt.getAudience().size() == 1 || clientId.equals(authorizedParty));
            if (!audienceValid || !validIssuer(provider, jwt)) {
                return invalidTokenResult();
            }
            return OAuth2TokenValidatorResult.success();
        };
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private boolean validIssuer(OAuthProvider provider, Jwt jwt) {
        String issuer = jwt.getIssuer() == null ? null : jwt.getIssuer().toString();
        if (provider == OAuthProvider.GOOGLE) {
            return "https://accounts.google.com".equals(issuer)
                    || "accounts.google.com".equals(issuer);
        }

        String tenantId = jwt.getClaimAsString("tid");
        if (tenantId == null || issuer == null) {
            return false;
        }
        try {
            String normalizedTenantId = UUID.fromString(tenantId).toString();
            return issuer.equals("https://login.microsoftonline.com/" + normalizedTenantId + "/v2.0");
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private OAuth2TokenValidatorResult invalidTokenResult() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "OAuth ID token validation failed.", null)
        );
    }

    private OAuthAuthenticationException invalidToken() {
        return new OAuthAuthenticationException(
                401,
                "INVALID_OAUTH_TOKEN",
                "The OAuth ID token is invalid or expired."
        );
    }
}
