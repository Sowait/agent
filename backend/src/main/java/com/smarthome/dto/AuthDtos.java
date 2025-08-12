package com.smarthome.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthDtos {
    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        @NotBlank
        private String captchaId; // 验证码ID
        @NotBlank
        private String captchaCode; // 验证码输入
    }

    @Data
    public static class RegisterRequest {
        @NotBlank
        @Size(min = 3, max = 20)
        private String username;
        @NotBlank
        @Size(min = 6, max = 50)
        private String password;
        @Email
        private String email;
        private String nickname;
    }

    @Data
    public static class TokenResponse {
        private String token;
        private String username;
        private String nickname;
        private String avatar;
    }
}