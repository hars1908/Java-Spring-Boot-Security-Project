package com.react.react.service;

import com.react.react.entity.PasswordResetToken;
import com.react.react.entity.User;
import com.react.react.repository.PasswordResetTokenRepository;
import com.react.react.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;


    @Override
    public User register(String username, String email, String password) {

        User user = User.builder()
                .username(username)
                .email(email)
                .password(encoder.encode(password))
                .role("USER")
                .build();
        return userRepository.save(user);
    }

    public void sendResetOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(10);

        PasswordResetToken token = PasswordResetToken.builder()
                .otp(otp)
                .expiryDate(expiry)
                .user(user)
                .build();

        passwordResetTokenRepository.save(token);

        emailService.sendOtp(email, otp);
    }

    // Step 2: Verify OTP
    public boolean verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        PasswordResetToken token = passwordResetTokenRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        return token.getOtp().equals(otp) && token.getExpiryDate().isAfter(LocalDateTime.now());
    }

    // Step 3: Reset password after OTP verification
    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);

        // cleanup OTP after successful reset
        passwordResetTokenRepository.findByUser(user).ifPresent(passwordResetTokenRepository::delete);
    }
}
