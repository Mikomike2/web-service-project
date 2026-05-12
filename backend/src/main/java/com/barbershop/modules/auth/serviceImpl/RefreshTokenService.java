package com.barbershop.modules.auth.serviceImpl;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barbershop.modules.auth.model.entity.RefreshToken;
import com.barbershop.modules.auth.repository.RefreshTokenRepository;
import com.barbershop.modules.auth.repository.UserRepository;

@Service
public class RefreshTokenService {

    // 7 days
    private static final long REFRESH_TOKEN_DURATION_MS = 7 * 24 * 60 * 60 * 1000L;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken createRefreshToken(Long userId) {
        // Delete any existing token for this user first
        userRepository.findById(userId).ifPresent(user ->
                refreshTokenRepository.deleteByUser(user));

        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID().toString(),
                userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found: " + userId)),
                Instant.now().plusMillis(REFRESH_TOKEN_DURATION_MS));

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired. Please log in again.");
        }
        return token;
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        userRepository.findById(userId).ifPresent(user ->
                refreshTokenRepository.deleteByUser(user));
    }
}
