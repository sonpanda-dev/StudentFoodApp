package com.pandafood.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {

    @NotBlank(message = "Nội dung tin nhắn không được để trống.")
    @Size(max = 2000, message = "Nội dung tin nhắn tối đa 2000 ký tự.")
    private String content;

    @Builder.Default
    private String type = "TEXT"; // TEXT, IMAGE, LOCATION, PLACE_SHARE

    private String receiverId;
}
