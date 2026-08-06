package com.centralhospital.auth.service;

import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.centralhospital.auth.dto.AuthResponse;
import com.centralhospital.auth.dto.LoginRequest;
import com.centralhospital.auth.entity.RefreshToken;
import com.centralhospital.auth.entity.User;
import com.centralhospital.auth.repository.RefreshTokenRepository;
import com.centralhospital.auth.repository.UserRepository;
import com.centralhospital.common.exception.ResourceNotFoundException;
import com.centralhospital.config.JwtService;

import jakarta.transaction.Transactional;

@Service
public class AuthService {
	private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            AuthMapper authMapper,
            BCryptPasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.authMapper = authMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Throws BadCredentialsException on failure -> mapped to 401 by GlobalExceptionHandler
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found", "USER_NOT_FOUND"));

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refreshToken(String rawRefreshToken) {
        String hash = hash(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHashAndRevokedFalse(hash)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid refresh token", "INVALID_REFRESH_TOKEN"));

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new ResourceNotFoundException("Refresh token expired", "REFRESH_TOKEN_EXPIRED");
        }

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found", "USER_NOT_FOUND"));

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return issueTokens(user);
    }

    @Transactional
    public void logout(UUID userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user, user.getId().toString(), user.getRole().getName());
        String refreshToken = jwtService.generateRefreshToken(user);

//        RefreshToken tokenRecord = RefreshToken.builder()
//                .userId(user.getId())
//                .tokenHash(hash(refreshToken))
//                .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
//                .revoked(false)
//                .build();
//        refreshTokenRepository.save(tokenRecord);
        RefreshToken tokenRecord = new RefreshToken();

        tokenRecord.setUserId(user.getId());
        tokenRecord.setTokenHash(hash(refreshToken));
        tokenRecord.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        tokenRecord.setRevoked(false);

        refreshTokenRepository.save(tokenRecord);

        return new AuthResponse(
                accessToken, refreshToken, jwtService.getAccessTokenExpiryMs() / 1000,
                authMapper.toUserResponse(user)
        );
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(value.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
