package com.pandafood.dto.owner;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerProfileResponse {

    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String businessLicense;
    private boolean verified;
    private String placeId;
    private String placeName;
    private BigDecimal ratingAverage;
    private Integer reviewCount;
}
