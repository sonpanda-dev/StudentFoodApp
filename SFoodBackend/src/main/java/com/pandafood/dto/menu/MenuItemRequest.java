package com.pandafood.dto.menu;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemRequest {

    private String categoryId;

    @NotBlank(message = "Tên món ăn không được để trống.")
    @Size(max = 255, message = "Tên món ăn tối đa 255 ký tự.")
    private String name;

    private String description;

    @NotNull(message = "Giá bán không được để trống.")
    @DecimalMin(value = "1000.0", message = "Giá bán tối thiểu 1.000 VNĐ.")
    private BigDecimal price;

    private BigDecimal originalPrice;

    private String imageUrl;

    @Builder.Default
    private Boolean isAvailable = true;

    @Builder.Default
    private Boolean isSignature = false;

    private Integer sortOrder;
}
