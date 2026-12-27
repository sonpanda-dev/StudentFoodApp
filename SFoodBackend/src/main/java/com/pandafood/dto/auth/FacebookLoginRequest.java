package com.pandafood.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FacebookLoginRequest {

    @NotBlank(message = "Facebook Access Token không được để trống.")
    private String accessToken;

    private String role; // STUDENT or OWNER
    private String universityId;
    private String deviceId;
    private String deviceName;
}
