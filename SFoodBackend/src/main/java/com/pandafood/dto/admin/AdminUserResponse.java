package com.pandafood.dto.admin;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponse {

    private String userId;
    private String username;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String role;   // STUDENT, OWNER, ADMIN
    private String status; // ACTIVE, BANNED, PENDING
    private String universityName;
    private Instant lastAccessAt;
    private Instant createdAt;
}
