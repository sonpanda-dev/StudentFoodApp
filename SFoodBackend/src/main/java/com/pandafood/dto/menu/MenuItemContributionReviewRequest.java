package com.pandafood.dto.menu;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemContributionReviewRequest {

    @NotBlank(message = "Trạng thái không được để trống (APPROVED hoặc REJECTED)")
    private String status;

    private String rejectionReason;
}
