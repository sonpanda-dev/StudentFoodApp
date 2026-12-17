package com.pandafood.dto.contribution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionCreateRequest {

    @NotBlank(message = "Đường dẫn ảnh không được để trống.")
    private String imageUrl;

    @Size(max = 255, message = "Chú thích ảnh tối đa 255 ký tự.")
    private String caption;

    private Boolean isCover;
}
