package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.entity.RefreshToken;
import com.app.sqlvisualizer_core_api.domain.user.entity.RefreshTokenFamily;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.RefreshTokenFamilyRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.RefreshTokenRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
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
import static org.mockito.Mockito.inOrder;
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

    @Mock
    private RefreshTokenFamilyRepository refreshTokenFamilyRepository;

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
        RefreshTokenFamily family = new RefreshTokenFamily(storedToken.getFamilyId(), null);
        when(refreshTokenRepository.findFamilyIdByTokenHash(storedToken.getTokenHash()))
                .thenReturn(Optional.of(family.getId()));
        when(refreshTokenFamilyRepository.findByIdForUpdate(family.getId()))
                .thenReturn(Optional.of(family));
        when(refreshTokenRepository.findByTokenHashForUpdate(storedToken.getTokenHash()))
                .thenReturn(Optional.of(storedToken));

        var refreshedTokens = service.refresh(initialTokens.getRefreshToken());

        assertNotEquals(initialTokens.getToken(), refreshedTokens.getToken());
        assertEquals(refreshedTokens.getToken(), refreshedTokens.getAccessToken());
        assertNotEquals(initialTokens.getRefreshToken(), refreshedTokens.getRefreshToken());
        assertEquals("Bearer", refreshedTokens.getTokenType());
        assertEquals(60, refreshedTokens.getExpiresIn());
        assertNotNull(storedToken.getRevokedAt());
        assertNull(family.getRevokedAt());
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
        InOrder order = inOrder(refreshTokenRepository, refreshTokenFamilyRepository);
        order.verify(refreshTokenRepository).findFamilyIdByTokenHash(storedToken.getTokenHash());
        order.verify(refreshTokenFamilyRepository).findByIdForUpdate(family.getId());
        order.verify(refreshTokenRepository).findByTokenHashForUpdate(storedToken.getTokenHash());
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
        RefreshTokenFamily family = new RefreshTokenFamily(storedToken.getFamilyId(), null);
        when(refreshTokenRepository.findFamilyIdByTokenHash(storedToken.getTokenHash()))
                .thenReturn(Optional.of(family.getId()));
        when(refreshTokenFamilyRepository.findByIdForUpdate(family.getId()))
                .thenReturn(Optional.of(family));
        when(refreshTokenRepository.findByTokenHashForUpdate(storedToken.getTokenHash()))
                .thenReturn(Optional.of(storedToken));

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.refresh(issuedTokens.getRefreshToken()));

        verify(refreshTokenRepository).revokeActiveTokensByFamilyId(
                eq(storedToken.getFamilyId()),
                any(Instant.class)
        );
        assertNotNull(family.getRevokedAt());
    }

    @Test
    void signoutRevokesFamilyUsingAnOldRotatedToken() {
        User user = User.builder().id(UUID.randomUUID()).email("test@example.com").build();
        when(repository.save(user)).thenReturn(user);
        var tokens = service.completeLogin(user);
        var tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        RefreshToken storedToken = tokenCaptor.getValue();
        storedToken.setRevokedAt(Instant.now().minusSeconds(1));
        RefreshTokenFamily family = new RefreshTokenFamily(storedToken.getFamilyId(), null);
        when(refreshTokenRepository.findFamilyIdByTokenHash(storedToken.getTokenHash()))
                .thenReturn(Optional.of(family.getId()));
        when(refreshTokenFamilyRepository.findByIdForUpdate(family.getId()))
                .thenReturn(Optional.of(family));

        service.signout(tokens.getRefreshToken());
        service.signout(tokens.getRefreshToken());

        assertNotNull(family.getRevokedAt());
        verify(refreshTokenRepository).revokeActiveTokensByFamilyId(eq(family.getId()), any(Instant.class));
        verify(refreshTokenRepository, never()).findByTokenHashForUpdate(any());
        InOrder order = inOrder(refreshTokenRepository, refreshTokenFamilyRepository);
        order.verify(refreshTokenRepository).findFamilyIdByTokenHash(storedToken.getTokenHash());
        order.verify(refreshTokenFamilyRepository).findByIdForUpdate(family.getId());
        order.verify(refreshTokenRepository).revokeActiveTokensByFamilyId(eq(family.getId()), any(Instant.class));
    }

    @Test
    void signoutOfUnknownTokenIsIdempotent() {
        service.signout("unknown");
        verify(refreshTokenFamilyRepository, never()).findByIdForUpdate(any());
        verify(refreshTokenRepository, never()).revokeActiveTokensByFamilyId(any(), any());
    }

    @Test
    void signoutDoesNotHideStorageFailures() {
        when(refreshTokenRepository.findFamilyIdByTokenHash(any()))
                .thenThrow(new IllegalStateException("database failure"));
        assertThrows(IllegalStateException.class, () -> service.signout("token"));
    }

    @Test
    void loginCreatesFamilyBeforeRefreshToken() {
        User user = User.builder().id(UUID.randomUUID()).email("test@example.com").build();
        when(repository.save(user)).thenReturn(user);

        service.completeLogin(user);

        var familyCaptor = ArgumentCaptor.forClass(RefreshTokenFamily.class);
        var tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        InOrder order = inOrder(refreshTokenFamilyRepository, refreshTokenRepository);
        order.verify(refreshTokenFamilyRepository).saveAndFlush(familyCaptor.capture());
        order.verify(refreshTokenRepository).save(tokenCaptor.capture());
        assertEquals(familyCaptor.getValue().getId(), tokenCaptor.getValue().getFamilyId());
    }

    @Test
    void refreshRejectsSignedOutFamilyWithoutRotating() {
        User user = User.builder().id(UUID.randomUUID()).email("test@example.com").build();
        when(repository.save(user)).thenReturn(user);
        var tokens = service.completeLogin(user);
        var tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        RefreshToken storedToken = tokenCaptor.getValue();
        RefreshTokenFamily family = new RefreshTokenFamily(storedToken.getFamilyId(), Instant.now());
        when(refreshTokenRepository.findFamilyIdByTokenHash(storedToken.getTokenHash()))
                .thenReturn(Optional.of(family.getId()));
        when(refreshTokenFamilyRepository.findByIdForUpdate(family.getId()))
                .thenReturn(Optional.of(family));

        assertThrows(InvalidRefreshTokenException.class, () -> service.refresh(tokens.getRefreshToken()));
        verify(refreshTokenRepository, never()).findByTokenHashForUpdate(any());
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }
}
