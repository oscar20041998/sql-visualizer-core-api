package com.app.sqlvisualizer_core_api.domain.user.service.impl;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthAuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthIdentityLinkResponse;
import com.app.sqlvisualizer_core_api.domain.user.entity.AuthIdentity;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.AuthIdentityRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.AuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationException;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthAuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthProvider;
import com.app.sqlvisualizer_core_api.domain.user.service.OAuthTokenVerifier;
import com.app.sqlvisualizer_core_api.domain.user.service.UserPreferencesService;
import com.app.sqlvisualizer_core_api.domain.user.service.VerifiedOAuthIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OAuthAuthenticationServiceImpl implements OAuthAuthenticationService {

    private final OAuthTokenVerifier tokenVerifier;
    private final AuthIdentityRepository authIdentityRepository;
    private final UserRepository userRepository;
    private final UserPreferencesService userPreferencesService;
    private final AuthenticationService authenticationService;

    @Transactional
    public AuthenticationResponse authenticate(OAuthAuthenticationRequest request) {
        VerifiedOAuthIdentity verifiedIdentity =
                tokenVerifier.verify(request.getProvider(), request.getIdToken());

        AuthIdentity existingIdentity = authIdentityRepository
                .findByIssuerAndSubject(verifiedIdentity.issuer(), verifiedIdentity.subject())
                .orElse(null);
        if (existingIdentity != null) {
            return authenticationService.completeLogin(existingIdentity.getUser());
        }

        String normalizedEmail = verifiedIdentity.email().trim().toLowerCase(Locale.ROOT);
        if (normalizedEmail.length() > 100) {
            throw new OAuthAuthenticationException(
                    422,
                    "OAUTH_EMAIL_INVALID",
                    "The provider email address exceeds the supported length."
            );
        }
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new OAuthAuthenticationException(
                    409,
                    "ACCOUNT_LINK_REQUIRED",
                    "This email belongs to an existing account. Sign in with that account's existing method."
            );
        }

        User user = User.builder()
                .username(createUsername(verifiedIdentity.provider()))
                .email(normalizedEmail)
                .passwordHash(null)
                .displayName(verifiedIdentity.displayName())
                .avatarUrl(verifiedIdentity.avatarUrl())
                .build();
        User savedUser = userRepository.save(user);
        userPreferencesService.initializeDefaultSettings(savedUser);

        authIdentityRepository.save(AuthIdentity.builder()
                .user(savedUser)
                .provider(verifiedIdentity.provider().value())
                .issuer(verifiedIdentity.issuer())
                .subject(verifiedIdentity.subject())
                .providerEmail(verifiedIdentity.email())
                .emailVerified(verifiedIdentity.emailVerified())
                .build());

        return authenticationService.completeLogin(savedUser);
    }

    @Transactional
    public OAuthIdentityLinkResponse linkIdentity(User user, OAuthAuthenticationRequest request) {
        VerifiedOAuthIdentity verifiedIdentity =
                tokenVerifier.verify(request.getProvider(), request.getIdToken());

        AuthIdentity existingIdentity = authIdentityRepository
                .findByIssuerAndSubject(verifiedIdentity.issuer(), verifiedIdentity.subject())
                .orElse(null);
        if (existingIdentity != null) {
            if (!existingIdentity.getUser().getId().equals(user.getId())) {
                throw new OAuthAuthenticationException(
                        409,
                        "OAUTH_IDENTITY_ALREADY_LINKED",
                        "This provider identity is already linked to another account."
                );
            }
            return new OAuthIdentityLinkResponse(verifiedIdentity.provider().value(), true);
        }

        authIdentityRepository.save(AuthIdentity.builder()
                .user(user)
                .provider(verifiedIdentity.provider().value())
                .issuer(verifiedIdentity.issuer())
                .subject(verifiedIdentity.subject())
                .providerEmail(verifiedIdentity.email())
                .emailVerified(verifiedIdentity.emailVerified())
                .build());

        return new OAuthIdentityLinkResponse(verifiedIdentity.provider().value(), true);
    }

    private String createUsername(OAuthProvider provider) {
        return provider.value() + "_" + UUID.randomUUID().toString().replace("-", "");
    }
}
