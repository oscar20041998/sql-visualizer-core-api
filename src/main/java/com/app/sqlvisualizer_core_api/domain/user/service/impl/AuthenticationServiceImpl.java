package com.app.sqlvisualizer_core_api.domain.user.service.impl;

import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.AuthenticationResponse;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegisterRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.RegistrationResponse;
import com.app.sqlvisualizer_core_api.domain.user.entity.RefreshToken;
import com.app.sqlvisualizer_core_api.domain.user.entity.RefreshTokenFamily;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.RefreshTokenFamilyRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.RefreshTokenRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.AuthenticationService;
import com.app.sqlvisualizer_core_api.domain.user.service.InvalidRefreshTokenException;
import com.app.sqlvisualizer_core_api.domain.user.service.UserPreferencesService;
import org.springframework.transaction.annotation.Transactional;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserPreferencesService userPreferencesService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenFamilyRepository refreshTokenFamilyRepository;

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration}")
    private long jwtRefreshExpiration;

    public AuthenticationServiceImpl(
            UserRepository repository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            UserPreferencesService userPreferencesService,
            RefreshTokenRepository refreshTokenRepository,
            RefreshTokenFamilyRepository refreshTokenFamilyRepository
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userPreferencesService = userPreferencesService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenFamilyRepository = refreshTokenFamilyRepository;
    }

    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        var user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        User savedUser = repository.save(user);
        userPreferencesService.initializeDefaultSettings(savedUser);
        
        return RegistrationResponse.builder()
                .userId(savedUser.getId().toString())
                .message("User registered successfully")
                .build();
    }

    @Transactional
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        return completeLogin(user);
    }

    @Transactional
    public AuthenticationResponse completeLogin(User user) {
        user.setLastLoginAt(Instant.now());
        User updatedUser = repository.save(user);

        UUID familyId = UUID.randomUUID();
        refreshTokenFamilyRepository.saveAndFlush(new RefreshTokenFamily(familyId, null));
        return createAuthenticationResponse(updatedUser, familyId);
    }

    private AuthenticationResponse createAuthenticationResponse(User user, UUID refreshTokenFamilyId) {
        var jwtToken = generateToken(user);
        var refreshToken = generateRefreshToken(user);
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(hashToken(refreshToken))
                .familyId(refreshTokenFamilyId)
                .expiresAt(Instant.now().plusMillis(jwtRefreshExpiration))
                .build());
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtExpiration / 1_000)
                .tokenType("Bearer")
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthenticationResponse refresh(String rawRefreshToken) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(rawRefreshToken)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidRefreshTokenException();
        }

        if (!"refresh".equals(claims.get("token_type", String.class))) {
            throw new InvalidRefreshTokenException();
        }

        String tokenHash = hashToken(rawRefreshToken);
        UUID familyId = refreshTokenRepository.findFamilyIdByTokenHash(tokenHash)
                .orElseThrow(InvalidRefreshTokenException::new);
        RefreshTokenFamily family = lockFamily(familyId);
        if (family.getRevokedAt() != null) {
            throw new InvalidRefreshTokenException();
        }
        RefreshToken storedToken = refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(InvalidRefreshTokenException::new);

        if (storedToken.getRevokedAt() != null) {
            revokeFamily(family);
            throw new InvalidRefreshTokenException();
        }

        if (!storedToken.getExpiresAt().isAfter(Instant.now())
                || !storedToken.getUser().getEmail().equals(claims.getSubject())) {
            throw new InvalidRefreshTokenException();
        }

        storedToken.setRevokedAt(Instant.now());
        return createAuthenticationResponse(storedToken.getUser(), storedToken.getFamilyId());
    }

    @Transactional
    public void signout(String rawRefreshToken) {
        refreshTokenRepository.findFamilyIdByTokenHash(hashToken(rawRefreshToken))
                .ifPresent(familyId -> revokeFamily(lockFamily(familyId)));
    }

    private RefreshTokenFamily lockFamily(UUID familyId) {
        return refreshTokenFamilyRepository.findByIdForUpdate(familyId)
                .orElseThrow(() -> new IllegalStateException("Refresh token family is missing."));
    }

    private void revokeFamily(RefreshTokenFamily family) {
        if (family.getRevokedAt() == null) {
            Instant now = Instant.now();
            family.setRevokedAt(now);
            refreshTokenRepository.revokeActiveTokensByFamilyId(family.getId(), now);
        }
    }

    public String generateToken(User user) {
        return buildToken(Map.of("token_type", "access"), user, jwtExpiration);
    }

    public String generateRefreshToken(User user) {
        return buildToken(Map.of("token_type", "refresh"), user, jwtRefreshExpiration);
    }

    private String buildToken(
            Map<String, Object> extraClaims,
            User user,
            long expiration
    ) {
        return Jwts
                .builder()
                .claims(extraClaims)
                .id(UUID.randomUUID().toString())
                .subject(user.getEmail())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey())
                .compact();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }
}
