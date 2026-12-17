package com.pandafood.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserStatusUpdateRequest {

    @NotBlank(message = "Trạng thái tài khoản không được để trống (ACTIVE, BANNED)")
    private String status;

    @Size(max = 500, message = "Lý do thay đổi trạng thái tối đa 500 ký tự")
    private String reason;
}
