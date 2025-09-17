package com.react.react.service;

import com.react.react.entity.User;

public interface UserService {

    User register(String username, String email, String password);

    void sendResetOtp(String email);

    boolean verifyOtp(String email, String otp);

    void resetPassword(String email, String newPassword);
}
