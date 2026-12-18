package com.pandafood.dto.user;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateUserRequest {

    private String fullName;
    private String username;
    private String avatarUrl;
    private String bio;
    private String gender;
    private LocalDate birthDate;
    private String universityId;
}
