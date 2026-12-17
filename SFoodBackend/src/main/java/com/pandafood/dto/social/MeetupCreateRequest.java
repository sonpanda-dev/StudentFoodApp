package com.pandafood.dto.social;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetupCreateRequest {

    @NotBlank(message = "Tiêu đề kèo đi ăn không được để trống.")
    private String title;

    private String placeId;

    @NotBlank(message = "Thời gian gặp mặt không được để trống.")
    private String dateTime;

    @Min(value = 2, message = "Số lượng người tham gia tối thiểu là 2.")
    @Builder.Default
    private int targetMembers = 4;
}
