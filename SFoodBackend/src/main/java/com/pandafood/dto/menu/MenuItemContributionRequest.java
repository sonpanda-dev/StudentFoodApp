package com.pandafood.dto.menu;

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
public class MenuItemContributionRequest {

    @NotBlank(message = "Tên loại thực đơn không được để trống")
    private String categoryName;

    @NotBlank(message = "Tên món ăn không được để trống")
    private String dishName;

    @NotNull(message = "Giá món ăn không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá món ăn phải lớn hơn hoặc bằng 0")
    private BigDecimal price;

    private String description;

    private String photoUrl;
}
