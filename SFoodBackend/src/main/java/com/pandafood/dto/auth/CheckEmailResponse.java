package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckEmailResponse {
    private String email;
    private Boolean isValidFormat;
    private Boolean isExists;
}
