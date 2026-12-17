package com.pandafood.dto.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveReportRequest {

    @NotBlank(message = "Hành động xử lý không được để trống (RESOLVED, REJECTED)")
    private String action;

    private String resolutionAction;

    @Size(max = 1000, message = "Ghi chú của admin tối đa 1000 ký tự")
    private String adminNote;
}
