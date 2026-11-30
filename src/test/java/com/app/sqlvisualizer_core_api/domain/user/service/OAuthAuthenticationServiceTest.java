package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthAuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.OAuthIdentityLinkResponse;
import com.app.sqlvisualizer_core_api.domain.user.entity.AuthIdentity;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.AuthIdentityRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.impl.OAuthAuthenticationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OAuthAuthenticationServiceTest {

    @Mock
    private OAuthTokenVerifier tokenVerifier;

    @Mock
    private AuthIdentityRepository authIdentityRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserPreferencesService userPreferencesService;

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private OAuthAuthenticationServiceImpl service;

    @Test
    void authenticatesExistingProviderIdentity() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        User user = user();
        AuthenticationResponse response = AuthenticationResponse.builder()
                .token("app-token")
                .refreshToken("refresh-token")
                .build();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.of(AuthIdentity.builder().user(user).build()));
        when(authenticationService.completeLogin(user)).thenReturn(response);

        AuthenticationResponse actual = service.authenticate(request);

        assertEquals(response, actual);
        verify(authenticationService).completeLogin(user);
        verify(userRepository, never()).save(any());
        verify(userPreferencesService, never()).initializeDefaultSettings(any());
    }

    @Test
    void createsUserAndIdentityForFirstProviderLogin() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        User savedUser = user();
        AuthenticationResponse response = AuthenticationResponse.builder()
                .token("app-token")
                .refreshToken("refresh-token")
                .build();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(authenticationService.completeLogin(savedUser)).thenReturn(response);

        AuthenticationResponse actual = service.authenticate(request);

        assertEquals(response, actual);
        verify(userPreferencesService).initializeDefaultSettings(savedUser);
        verify(authIdentityRepository).save(any(AuthIdentity.class));
        verify(authenticationService).completeLogin(savedUser);
        assertNull(savedUser.getPasswordHash());
        assertEquals("alice@example.com", savedUser.getEmail());
    }

    @Test
    void doesNotAutomaticallyLinkAnExistingEmail() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("alice@example.com"))
                .thenReturn(Optional.of(user()));

        OAuthAuthenticationException exception = assertThrows(
                OAuthAuthenticationException.class,
                () -> service.authenticate(request)
        );

        assertEquals(409, exception.getStatus());
        assertEquals("ACCOUNT_LINK_REQUIRED", exception.getCode());
        verify(userRepository, never()).save(any());
        verify(authenticationService, never()).completeLogin(any());
    }

    @Test
    void linksNewIdentityToAuthenticatedUser() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        User user = user();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.empty());

        OAuthIdentityLinkResponse response = service.linkIdentity(user, request);

        assertEquals(new OAuthIdentityLinkResponse("google", true), response);
        ArgumentCaptor<AuthIdentity> identityCaptor = ArgumentCaptor.forClass(AuthIdentity.class);
        verify(authIdentityRepository).save(identityCaptor.capture());
        assertEquals(user, identityCaptor.getValue().getUser());
        assertEquals(verifiedIdentity.issuer(), identityCaptor.getValue().getIssuer());
        assertEquals(verifiedIdentity.subject(), identityCaptor.getValue().getSubject());
    }

    @Test
    void linkingSameIdentityToSameUserIsIdempotent() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        User user = user();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.of(AuthIdentity.builder().user(user).build()));

        OAuthIdentityLinkResponse response = service.linkIdentity(user, request);

        assertEquals(new OAuthIdentityLinkResponse("google", true), response);
        verify(authIdentityRepository, never()).save(any(AuthIdentity.class));
    }

    @Test
    void refusesToLinkIdentityOwnedByAnotherUser() {
        OAuthAuthenticationRequest request = request();
        VerifiedOAuthIdentity verifiedIdentity = verifiedIdentity();
        User anotherUser = User.builder().id(UUID.randomUUID()).build();
        when(tokenVerifier.verify("google", "provider-token")).thenReturn(verifiedIdentity);
        when(authIdentityRepository.findByIssuerAndSubject(
                verifiedIdentity.issuer(), verifiedIdentity.subject()))
                .thenReturn(Optional.of(AuthIdentity.builder().user(anotherUser).build()));

        OAuthAuthenticationException exception = assertThrows(
                OAuthAuthenticationException.class,
                () -> service.linkIdentity(user(), request)
        );

        assertEquals(409, exception.getStatus());
        assertEquals("OAUTH_IDENTITY_ALREADY_LINKED", exception.getCode());
        verify(authIdentityRepository, never()).save(any(AuthIdentity.class));
    }

    private OAuthAuthenticationRequest request() {
        OAuthAuthenticationRequest request = new OAuthAuthenticationRequest();
        request.setProvider("google");
        request.setIdToken("provider-token");
        return request;
    }

    private VerifiedOAuthIdentity verifiedIdentity() {
        return new VerifiedOAuthIdentity(
                OAuthProvider.GOOGLE,
                "https://accounts.google.com",
                "provider-subject",
                "Alice@Example.com",
                true,
                "Alice Example",
                "https://example.com/avatar.png"
        );
    }

    private User user() {
        return User.builder()
                .id(UUID.randomUUID())
                .username("google_random")
                .email("alice@example.com")
                .displayName("Alice Example")
                .passwordHash(null)
                .build();
    }
}
