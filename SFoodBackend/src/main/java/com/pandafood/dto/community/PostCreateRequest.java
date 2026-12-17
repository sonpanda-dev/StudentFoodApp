package com.pandafood.dto.community;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostCreateRequest {

    @Size(max = 255, message = "Tiêu đề bài viết không được vượt quá 255 ký tự.")
    private String title;

    @NotBlank(message = "Nội dung bài viết không được để trống.")
    @Size(min = 5, max = 3000, message = "Nội dung bài viết phải từ 5 đến 3000 ký tự.")
    private String content;

    private List<String> images;

    private String videoUrl;

    private String placeId;

    private String universityId;
}
