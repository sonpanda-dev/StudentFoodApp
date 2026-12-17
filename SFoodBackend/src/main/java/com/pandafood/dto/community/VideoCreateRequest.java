package com.pandafood.dto.community;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoCreateRequest {

    @NotBlank(message = "Tiêu đề video không được để trống.")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự.")
    private String title;

    @Size(max = 2000, message = "Mô tả video không được vượt quá 2000 ký tự.")
    private String content;

    @NotBlank(message = "Đường dẫn video không được để trống.")
    private String videoUrl;

    private String thumbnailUrl;

    private String placeId;

    private String universityId;
}
