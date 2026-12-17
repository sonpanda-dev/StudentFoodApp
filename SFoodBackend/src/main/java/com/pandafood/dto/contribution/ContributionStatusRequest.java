package com.pandafood.dto.contribution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionStatusRequest {

    @NotBlank(message = "Trạng thái phê duyệt không được để trống.")
    @Pattern(regexp = "^(APPROVED|REJECTED)$", message = "Trạng thái chỉ chấp nhận APPROVED hoặc REJECTED.")
    private String status;
}
