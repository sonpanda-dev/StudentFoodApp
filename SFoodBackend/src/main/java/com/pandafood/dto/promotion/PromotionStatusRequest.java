package com.pandafood.dto.promotion;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionStatusRequest {

    @NotNull(message = "Trạng thái kích hoạt (isActive) không được để trống.")
    private Boolean isActive;
}
