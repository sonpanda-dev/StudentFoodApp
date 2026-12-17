package com.pandafood.dto.promotion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionVoteRequest {

    @NotBlank(message = "Loại bình chọn không được để trống.")
    @Pattern(regexp = "^(STILL_VALID|EXPIRED)$", message = "Chỉ chấp nhận STILL_VALID hoặc EXPIRED.")
    private String voteType;
}
