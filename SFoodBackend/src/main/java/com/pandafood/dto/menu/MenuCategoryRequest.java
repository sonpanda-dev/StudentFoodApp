package com.pandafood.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryRequest {

    @NotBlank(message = "Tên nhóm danh mục không được để trống.")
    @Size(max = 100, message = "Tên nhóm danh mục tối đa 100 ký tự.")
    private String name;

    private Integer sortOrder;
}
