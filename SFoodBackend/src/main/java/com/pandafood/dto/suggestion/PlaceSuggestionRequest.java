package com.pandafood.dto.suggestion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceSuggestionRequest {
    @NotBlank(message = "Tên quán không được để trống")
    private String placeName;

    private String placeType;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    @NotNull(message = "Vĩ độ (latitude) không được để trống")
    private BigDecimal latitude;

    @NotNull(message = "Kinh độ (longitude) không được để trống")
    private BigDecimal longitude;
    private String phone;
    private String website;
    private String openingHours;
    private String priceRange;
    private String cuisine;
    private String description;
    private List<String> images;
    private List<String> features;
}
