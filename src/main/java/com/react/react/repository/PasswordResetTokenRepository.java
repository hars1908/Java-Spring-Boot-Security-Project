package com.react.react.repository;

import com.react.react.entity.PasswordResetToken;
import com.react.react.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,Long> {

    Optional<PasswordResetToken> findByUser(User user);
    Optional<PasswordResetToken> findByOtp(String otp);
}
