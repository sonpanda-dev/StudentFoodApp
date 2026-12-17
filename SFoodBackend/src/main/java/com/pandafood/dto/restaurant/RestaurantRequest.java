package com.pandafood.dto.restaurant;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequest {

    @NotBlank(message = "Tên quán không được để trống")
    private String name;

    @NotBlank(message = "Địa chỉ quán không được để trống")
    private String address;

    private BigDecimal latitude;
    private BigDecimal longitude;
    private String phoneNumber;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String openingHours;
    private String categories;
}
