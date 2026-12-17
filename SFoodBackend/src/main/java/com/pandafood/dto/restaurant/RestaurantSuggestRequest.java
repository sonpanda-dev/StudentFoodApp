package com.pandafood.dto.restaurant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSuggestRequest {

    @NotBlank(message = "Tên quán ăn không được để trống")
    private String name;

    @NotBlank(message = "Địa chỉ quán ăn không được để trống")
    private String address;

    @NotNull(message = "Vĩ độ GPS không được để trống")
    private BigDecimal latitude;

    @NotNull(message = "Kinh độ GPS không được để trống")
    private BigDecimal longitude;

    private String photoUrl;
    private BigDecimal estimatedPrice;
    private String notes;
}
