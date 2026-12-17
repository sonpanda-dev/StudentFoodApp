package com.pandafood.dto.owner;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerPlaceUpdateRequest {

    @Size(max = 255, message = "Tên quán ăn tối đa 255 ký tự")
    private String name;

    @Size(max = 20, message = "Số điện thoại hotline tối đa 20 ký tự")
    private String phoneNumber;

    @Size(max = 255, message = "Địa chỉ quán ăn tối đa 255 ký tự")
    private String address;

    @Size(max = 100, message = "Giờ mở cửa tối đa 100 ký tự")
    private String openingHours;

    private String description;

    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private String cuisine;

    private List<String> photos;

    private List<String> amenities;
}
