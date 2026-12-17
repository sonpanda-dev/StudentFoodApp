package com.pandafood.dto.community;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostCommentCreateRequest {

    @NotBlank(message = "Nội dung bình luận không được để trống.")
    @Size(min = 1, max = 1000, message = "Nội dung bình luận tối đa 1000 ký tự.")
    private String content;

    private String parentCommentId;

    private String replyToUserId;
}
