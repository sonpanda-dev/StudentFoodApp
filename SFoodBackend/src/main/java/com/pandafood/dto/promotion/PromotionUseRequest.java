package com.pandafood.dto.promotion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionUseRequest {

    @NotBlank(message = "ID quán ăn không được để trống")
    private String placeId;

    @NotBlank(message = "Mã voucher không được để trống")
    private String promoCode;

    @NotNull(message = "Giá trị đơn hàng không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá trị đơn hàng phải lớn hơn 0")
    private BigDecimal orderAmount;
}
