package com.ahmed.UserManagement.services;

import java.time.Instant;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.time.temporal.ChronoUnit;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.entities.RefreshToken;
import org.springframework.transaction.annotation.Transactional;
import com.ahmed.UserManagement.repositories.refreshTokenRepository;

@Service
@Transactional
public class RefreshTokenService {

    private final refreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private static final long REFRESH_TOKEN_EXPIRATION_DAYS = 7;

    public RefreshTokenService(
            refreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    public String hashToken(String token) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

            byte[] hash = messageDigest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Could not hash refresh token", ex);
        }
    }

    public String createRefreshToken(AppUser user) {

        String rawToken = jwtService.generateRefreshToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setUser(user);
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setExpiredAt(Instant.now().plus(
                REFRESH_TOKEN_EXPIRATION_DAYS,
                ChronoUnit.DAYS));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    public AppUser validateAndRevoke(String rawToken) {
        String tokenHash = hashToken(rawToken);

        RefreshToken storedToken = refreshTokenRepository.findBytokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid refresh token"));

        if (storedToken.getRevokedAt() != null) {
            throw new IllegalArgumentException(
                    "Refresh token has been revoked");
        }

        if (storedToken.getExpiredAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException(
                    "Refresh token has expired");
        }

        storedToken.setRevokedAt(Instant.now());

        refreshTokenRepository.save(storedToken);

        return storedToken.getUser();
    }

    public void revokeToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Refresh token is required");
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken storedToken = refreshTokenRepository.findBytokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid refresh token"));

        if (storedToken.getRevokedAt() != null) {
            return;
        }

        storedToken.setRevokedAt(Instant.now());

        refreshTokenRepository.save(storedToken);
    }
}