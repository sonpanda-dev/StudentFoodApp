package com.pandafood.dto.auth;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private String userId;
    private String username;
    private String email;
    private String fullName;
    private String role;
    private String status;
    private Instant createdAt;
}
