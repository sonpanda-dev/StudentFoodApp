package com.pandafood.dto.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleLoginRequest {

    private String idToken;

    private String accessToken;

    private String role; // STUDENT or OWNER
    private String universityId;
    private String deviceId;
    private String deviceName;
}
