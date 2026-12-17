package com.pandafood.dto.user;

import com.pandafood.common.Role;
import com.pandafood.common.UserStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private String userId;
    private String username;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String bio;
    private String gender;
    private LocalDate birthDate;
    private Role role;
    private UserStatus status;
    private String universityId;
    private String universityName;
    private String universityShortName;
    private Integer rewardPoints;
    private Integer totalReviews;
    private String reviewerBadge;
    private Instant createdAt;
}
