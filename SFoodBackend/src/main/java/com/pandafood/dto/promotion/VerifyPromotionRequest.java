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
public class VerifyPromotionRequest {

    @NotBlank(message = "Mã quán ăn (placeId) không được để trống.")
    private String placeId;

    @NotBlank(message = "Mã voucher (promoCode) không được để trống.")
    private String promoCode;

    @NotNull(message = "Giá trị đơn hàng không được để trống.")
    @DecimalMin(value = "0.0", message = "Giá trị đơn hàng không được âm.")
    private BigDecimal orderAmount;
}
