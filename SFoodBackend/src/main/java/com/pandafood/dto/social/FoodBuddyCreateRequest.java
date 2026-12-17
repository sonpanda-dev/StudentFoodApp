package com.pandafood.dto.social;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodBuddyCreateRequest {

    @NotBlank(message = "Bữa ăn không được để trống (LUNCH, DINNER, SNACK, COFFEE).")
    private String mealType;

    @NotBlank(message = "Lời nhắn rủ bạn ăn không được để trống.")
    @Size(min = 5, max = 500, message = "Lời nhắn phải từ 5 đến 500 ký tự.")
    private String message;

    private String location;

    private String placeId;

    private String universityId;
}
