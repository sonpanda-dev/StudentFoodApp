package com.pandafood.dto.review;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCreateRequest {

    @NotNull(message = "Điểm đánh giá không được để trống.")
    @DecimalMin(value = "1.0", message = "Điểm đánh giá tối thiểu là 1.0 sao.")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá tối đa là 5.0 sao.")
    private BigDecimal rating;

    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự.")
    private String title;

    @NotBlank(message = "Nội dung đánh giá không được để trống.")
    @Size(min = 5, max = 2000, message = "Nội dung đánh giá phải từ 5 đến 2.000 ký tự.")
    private String content;

    @Setter(AccessLevel.NONE)
    private String tags;

    @JsonIgnore
    public void setTags(String tags) {
        this.tags = tags;
    }

    @JsonSetter("tags")
    public void setTagsRaw(Object raw) {
        if (raw == null) {
            this.tags = null;
        } else if (raw instanceof String s) {
            this.tags = s.trim();
        } else if (raw instanceof Collection<?> col) {
            List<String> parts = new ArrayList<>();
            for (Object item : col) {
                if (item != null && !item.toString().isBlank()) {
                    String s = item.toString().trim();
                    parts.add(s.startsWith("#") ? s : "#" + s);
                }
            }
            this.tags = parts.isEmpty() ? null : String.join(" ", parts);
        } else {
            this.tags = raw.toString().trim();
        }
    }

    @JsonAlias({"images", "media_urls"})
    private List<String> mediaUrls;

    @DecimalMin(value = "1.0", message = "Điểm hương vị tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm hương vị tối đa là 5.0.")
    private BigDecimal tasteRating;

    @DecimalMin(value = "1.0", message = "Điểm khẩu phần tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm khẩu phần tối đa là 5.0.")
    private BigDecimal portionRating;

    @DecimalMin(value = "1.0", message = "Điểm vệ sinh tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm vệ sinh tối đa là 5.0.")
    private BigDecimal hygieneRating;

    @DecimalMin(value = "1.0", message = "Điểm giá cả tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm giá cả tối đa là 5.0.")
    private BigDecimal priceRating;

    @DecimalMin(value = "1.0", message = "Điểm không gian tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm không gian tối đa là 5.0.")
    private BigDecimal spaceRating;

    @DecimalMin(value = "1.0", message = "Điểm phục vụ tối thiểu là 1.0.")
    @DecimalMax(value = "5.0", message = "Điểm phục vụ tối đa là 5.0.")
    private BigDecimal serviceRating;

    @DecimalMin(value = "0.0", message = "Chi phí không hợp lệ.")
    private BigDecimal spentAmount;

    private List<String> orderedItems;

    // Trải nghiệm thực tế: DINE_IN | TAKEAWAY | DELIVERY
    private String diningMode;

    // Thời điểm trải nghiệm: MORNING | NOON | EVENING | LATE_NIGHT
    private String visitTimeSlot;

    // Ngày trải nghiệm (ISO YYYY-MM-DD)
    private String visitedAt;
}
