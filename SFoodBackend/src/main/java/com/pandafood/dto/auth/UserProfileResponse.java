package com.pandafood.dto.auth;

import lombok.*;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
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
    private String reviewerBadge;
    private Map<String, Object> profile;
    private Instant createdAt;
    private Instant lastAccessAt;
}
