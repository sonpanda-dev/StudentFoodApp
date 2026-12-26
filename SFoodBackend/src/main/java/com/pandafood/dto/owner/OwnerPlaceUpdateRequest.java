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

    @Size(max = 255, message = "Website tối đa 255 ký tự")
    private String website;

    @Size(max = 255, message = "Địa chỉ quán ăn tối đa 255 ký tự")
    private String address;

    private BigDecimal latitude;

    private BigDecimal longitude;

    @Size(max = 255, message = "Mốc chỉ đường tối đa 255 ký tự")
    private String landmarkHint;

    @Size(max = 100, message = "Giờ mở cửa tối đa 100 ký tự")
    private String openingHours;

    @Size(max = 255, message = "Khung giờ bán tối đa 255 ký tự")
    private String timeSlots;

    @Size(max = 30, message = "Trạng thái bán hàng tối đa 30 ký tự")
    private String liveStatus;

    @Size(max = 50, message = "Loại hình quán tối đa 50 ký tự")
    private String type;

    @Size(max = 30, message = "Mô hình quán tối đa 30 ký tự")
    private String spotType;

    private String description;

    @Size(max = 255, message = "Ghi chú ưu đãi sinh viên tối đa 255 ký tự")
    private String studentDiscountNote;

    private Boolean groupFriendly;

    private Boolean studyFriendly;

    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private String cuisine;

    @Size(max = 500, message = "Ảnh đại diện tối đa 500 ký tự")
    private String avatarUrl;

    @Size(max = 500, message = "Ảnh bìa tối đa 500 ký tự")
    private String coverUrl;

    private List<String> photos;

    private List<String> amenities;

    private List<String> bestForTags;
}
