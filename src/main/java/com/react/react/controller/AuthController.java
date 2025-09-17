package com.react.react.controller;

import com.react.react.config.JwtUtil;
import com.react.react.dto.*;
import com.react.react.entity.User;
import com.react.react.service.RefreshTokenService;
import com.react.react.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        String token = jwtUtil.generateToken(request.getUsername());
        String refreshToken = refreshTokenService.createRefreshToken(request.getUsername()).getToken();

        return new AuthResponse(token, refreshToken);
    }

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest request) {
        return userService.register(request.getUsername(),
                request.getEmail(), request.getPassword());
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgetPasswordRequest request) {
        userService.sendResetOtp(request.getEmail());
        return "OTP sent to email!";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody VerifyOtpRequest request) {
        boolean valid = userService.verifyOtp(request.getEmail(), request.getOtp());
        return valid ? "OTP verified, you can now reset password." : "Invalid or expired OTP";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request.getEmail(), request.getNewPassword());
        return "Password reset successful!";
    }

    @PostMapping("/refresh-token")
    public AuthResponse refreshToken(@RequestBody RefreshTokenRequest request) {
        String newAccessToken = refreshTokenService.generateNewAccessToken(request.getRefreshToken(), jwtUtil);
        return new AuthResponse(newAccessToken, request.getRefreshToken());
    }
}
