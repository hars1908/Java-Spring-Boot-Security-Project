package com.react.react.service;

import com.react.react.config.JwtUtil;
import com.react.react.entity.RefreshToken;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(String username);

    RefreshToken verifyExpiration(RefreshToken token);

    String generateNewAccessToken(String refreshTokenStr, JwtUtil jwtService);
}
