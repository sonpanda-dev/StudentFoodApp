package com.pandafood.dto.admin;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminClaimApprovalRequest {

    private String action; // APPROVE, REJECT

    @Size(max = 1000, message = "Lý do từ chối tối đa 1000 ký tự")
    private String reason;
}
