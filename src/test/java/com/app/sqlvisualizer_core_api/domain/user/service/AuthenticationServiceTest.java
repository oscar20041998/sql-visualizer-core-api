package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.entity.RefreshToken;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.RefreshTokenRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserPreferencesService userPreferencesService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "secretKey",
                Base64.getEncoder().encodeToString(new byte[32]));
        ReflectionTestUtils.setField(service, "jwtExpiration", 60_000L);
        ReflectionTestUtils.setField(service, "jwtRefreshExpiration", 600_000L);
    }

    @Test
    void authenticateRecordsTimeAfterSuccessfulAuthentication() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .passwordHash("hash")
                .build();
        when(repository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);

        Instant beforeLogin = Instant.now();
        var response = service.authenticate(new AuthenticationRequest(user.getEmail(), "password"));
        Instant afterLogin = Instant.now();

        verify(authenticationManager).authenticate(any());
        verify(repository).save(user);
        assertEquals(user.getLastLoginAt(), response.getLastLoginAt());
        assertFalse(user.getLastLoginAt().isBefore(beforeLogin));
        assertFalse(user.getLastLoginAt().isAfter(afterLogin));
    }

    @Test
    void registerInitializesDefaultSettingsForNewUser() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .passwordHash("encoded-password")
                .build();
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");
        when(repository.save(any(User.class))).thenReturn(user);

        var response = service.register(new com.app.sqlvisualizer_core_api.domain.user.dto.RegisterRequest(
                user.getUsername(), user.getEmail(), "password"));

        verify(repository).save(any(User.class));
        verify(userPreferencesService).initializeDefaultSettings(user);
        assertEquals(user.getId().toString(), response.getUserId());
    }

    @Test
    void authenticateDoesNotRecordTimeWhenAuthenticationFails() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .passwordHash("hash")
                .build();
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class,
                () -> service.authenticate(new AuthenticationRequest(user.getEmail(), "wrong-password")));

        verify(repository, never()).findByEmail(any());
        verify(repository, never()).save(any());
        assertNull(user.getLastLoginAt());
    }

    @Test
    void refreshRotatesRefreshTokenAndRevokesThePreviousOne() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .build();
        when(repository.save(user)).thenReturn(user);

        var initialTokens = service.completeLogin(user);
        var storedTokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(storedTokenCaptor.capture());
        RefreshToken storedToken = storedTokenCaptor.getValue();
        when(refreshTokenRepository.findByTokenHashForUpdate(storedToken.getTokenHash()))
                .thenReturn(Optional.of(storedToken));

        var refreshedTokens = service.refresh(initialTokens.getRefreshToken());

        assertNotEquals(initialTokens.getToken(), refreshedTokens.getToken());
        assertEquals(refreshedTokens.getToken(), refreshedTokens.getAccessToken());
        assertNotEquals(initialTokens.getRefreshToken(), refreshedTokens.getRefreshToken());
        assertEquals("Bearer", refreshedTokens.getTokenType());
        assertEquals(60, refreshedTokens.getExpiresIn());
        assertNotNull(storedToken.getRevokedAt());
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void rejectsAccessTokenAsRefreshToken() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .build();

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.refresh(service.generateToken(user)));

        verify(refreshTokenRepository, never()).findByTokenHashForUpdate(any());
    }

    @Test
    void replayingRevokedRefreshTokenRevokesItsTokenFamily() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .build();
        when(repository.save(user)).thenReturn(user);
        var issuedTokens = service.completeLogin(user);
        var storedTokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(storedTokenCaptor.capture());
        RefreshToken storedToken = storedTokenCaptor.getValue();
        storedToken.setRevokedAt(Instant.now().minusSeconds(1));
        when(refreshTokenRepository.findByTokenHashForUpdate(storedToken.getTokenHash()))
                .thenReturn(Optional.of(storedToken));

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.refresh(issuedTokens.getRefreshToken()));

        verify(refreshTokenRepository).revokeActiveTokensByFamilyId(
                eq(storedToken.getFamilyId()),
                any(Instant.class)
        );
    }
}
