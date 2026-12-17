package com.pandafood.dto.review;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateRequest {

    @NotBlank(message = "Nội dung bình luận không được để trống.")
    @Size(max = 1000, message = "Nội dung bình luận tối đa 1.000 ký tự.")
    private String content;

    private String parentCommentId;

    private String replyToUserId;
}
