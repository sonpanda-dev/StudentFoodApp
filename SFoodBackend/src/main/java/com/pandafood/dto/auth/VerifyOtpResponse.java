package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpResponse {
    private String verificationToken;
    private Long expiresInSeconds;
}
