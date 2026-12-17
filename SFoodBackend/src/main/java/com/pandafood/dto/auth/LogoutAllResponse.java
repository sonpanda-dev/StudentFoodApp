package com.pandafood.dto.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogoutAllResponse {
    private Integer revokedSessions;
}
