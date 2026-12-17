package com.pandafood.dto.review;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewReplyRequest {

    @NotBlank(message = "Nội dung phản hồi không được để trống.")
    @Size(max = 1000, message = "Nội dung phản hồi tối đa 1.000 ký tự.")
    private String reply;
}
