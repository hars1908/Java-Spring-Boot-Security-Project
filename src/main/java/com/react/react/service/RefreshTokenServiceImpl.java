package com.react.react.service;

import com.react.react.config.JwtUtil;
import com.react.react.entity.RefreshToken;
import com.react.react.entity.User;
import com.react.react.repository.RefreshTokenRepository;
import com.react.react.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService{

    private final RefreshTokenRepository refreshTokenRepo;
    private final UserRepository userRepo;

    private static final long REFRESH_TOKEN_DURATION = 1000 * 60 * 30;

    @Override
    public RefreshToken createRefreshToken(String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenRepo.deleteByUser(user); // only one active refresh token per user

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(REFRESH_TOKEN_DURATION))
                .build();

        return refreshTokenRepo.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepo.delete(token);
            throw new RuntimeException("Refresh token expired. Please login again.");
        }
        return token;
    }

    @Override
    public String generateNewAccessToken(String refreshTokenStr, JwtUtil jwtService) {
        RefreshToken refreshToken = refreshTokenRepo.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        RefreshToken validToken = verifyExpiration(refreshToken);
        return jwtService.generateToken(validToken.getUser().getUsername());
    }
}
