package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    @Builder.Default
    private String tokenType = "Bearer";
    private String accessToken;
    private Long accessTokenExpiresIn;
    private String refreshToken;
    private Long refreshTokenExpiresIn;
    private UserMetadata user;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserMetadata {
        private String userId;
        private String username;
        private String email;
        private String fullName;
        private String avatarUrl;
        private String role;
        private String status;
        private String universityId;
        private String universityName;
        private String universityShortName;
        private String gender;
        private java.time.LocalDate birthDate;
        private String bio;
    }
}
