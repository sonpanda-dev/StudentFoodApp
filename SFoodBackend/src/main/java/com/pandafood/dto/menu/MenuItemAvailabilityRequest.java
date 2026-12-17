package com.pandafood.dto.menu;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemAvailabilityRequest {

    @NotNull(message = "Trạng thái còn/hết món (isAvailable) không được để trống.")
    private Boolean isAvailable;
}
