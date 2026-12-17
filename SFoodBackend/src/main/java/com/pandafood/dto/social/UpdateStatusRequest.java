package com.pandafood.dto.social;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatusRequest {

    @NotBlank(message = "Trạng thái không được để trống (MATCHED hoặc CANCELLED).")
    private String status;
}
