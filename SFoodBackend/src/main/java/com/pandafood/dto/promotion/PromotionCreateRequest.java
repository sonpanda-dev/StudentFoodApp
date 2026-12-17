package com.pandafood.dto.promotion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Request tạo ưu đãi / deal tại quán (không bắt buộc mã code, đơn tối thiểu hay số lượng).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionCreateRequest {

    @NotBlank(message = "Tiêu đề ưu đãi không được để trống.")
    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự.")
    private String title;

    private String description;

    @Size(max = 60, message = "Nhãn nổi bật tối đa 60 ký tự.")
    private String dealTag;

    @Size(max = 255, message = "Điều kiện áp dụng tối đa 255 ký tự.")
    private String conditionText;

    // Optional fields (không bắt buộc cho mô hình bảng tin ưu đãi)
    @Size(max = 50, message = "Mã ưu đãi tối đa 50 ký tự.")
    private String promoCode;

    @Builder.Default
    private String discountType = "INFO"; // INFO, PERCENT, FIXED, FREEBIE, COMBO

    @Builder.Default
    private BigDecimal discountValue = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal minOrderValue = BigDecimal.ZERO;

    @Builder.Default
    private Integer quantity = 0;

    private Instant startDate;

    private Instant endDate;
}
