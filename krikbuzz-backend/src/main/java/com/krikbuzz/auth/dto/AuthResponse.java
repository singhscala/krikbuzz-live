package com.krikbuzz.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private UserResponse user;

    @Getter
    @AllArgsConstructor
    public static class UserResponse {

        private Long id;
        private String name;
        private String email;
        private String role;
    }
}
