package com.pandafood.dto.owner;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationChangeRequest {

    @NotBlank(message = "Địa chỉ mới không được để trống")
    @Size(max = 255, message = "Địa chỉ mới tối đa 255 ký tự")
    private String address;

    @NotNull(message = "Vĩ độ (latitude) không được để trống")
    private BigDecimal latitude;

    @NotNull(message = "Kinh độ (longitude) không được để trống")
    private BigDecimal longitude;

    @Size(max = 500, message = "Lý do tối đa 500 ký tự")
    private String reason;

    private List<String> proofImages;
}
