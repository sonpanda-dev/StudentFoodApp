package com.pandafood.dto.social;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SquadCreateRequest {

    @NotBlank(message = "Tên hội nhóm không được để trống.")
    @Size(min = 3, max = 150, message = "Tên hội nhóm phải từ 3 đến 150 ký tự.")
    private String name;

    private String description;

    private String emoji;

    private String category;

    private String location;

    private String universityId;
}
