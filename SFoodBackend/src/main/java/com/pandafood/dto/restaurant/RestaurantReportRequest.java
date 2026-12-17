package com.pandafood.dto.restaurant;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantReportRequest {

    @NotBlank(message = "Loại vi phạm không được để trống")
    private String reportType; // CLOSED, WRONG_LOCATION, WRONG_NAME, INCORRECT_INFO, DUPLICATE, OTHER

    private String description;
    private List<String> evidenceImages;
}
