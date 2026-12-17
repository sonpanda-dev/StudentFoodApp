package com.pandafood.dto.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReportRequest {

    @NotBlank(message = "Loại đối tượng bị báo cáo không được để trống (PLACE, USER, POST, REVIEW, COMMENT)")
    private String targetType;

    @NotBlank(message = "Mã đối tượng bị báo cáo không được để trống")
    private String targetId;

    @NotBlank(message = "Loại vi phạm không được để trống")
    private String reportType; // CLOSED, WRONG_LOCATION, WRONG_NAME, INCORRECT_INFO, DUPLICATE, SPAM, INAPPROPRIATE, OTHER

    private String reportTypeCustom;

    @Size(max = 2000, message = "Mô tả chi tiết vi phạm tối đa 2000 ký tự")
    private String description;

    private List<String> evidenceImages;
}
