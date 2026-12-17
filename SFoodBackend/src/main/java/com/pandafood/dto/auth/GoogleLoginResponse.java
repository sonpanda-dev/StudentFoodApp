package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginResponse {
    @Builder.Default
    private String tokenType = "Bearer";
    private String accessToken;
    private Long accessTokenExpiresIn;
    private String refreshToken;
    private Long refreshTokenExpiresIn;
    private LoginResponse.UserMetadata user;
    private Boolean isNewUser;
}
