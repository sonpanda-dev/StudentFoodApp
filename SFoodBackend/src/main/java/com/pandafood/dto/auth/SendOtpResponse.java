package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendOtpResponse {
    private String email;
    private Long expiresInSeconds;
    private Long resendAfterSeconds;
}
