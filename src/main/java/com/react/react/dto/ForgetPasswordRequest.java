package com.react.react.dto;

import lombok.Data;

@Data
public class ForgetPasswordRequest {
    private String email;
    private String newPassword;
}
