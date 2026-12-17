package com.pandafood.dto.restaurant;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniversityResponse {
    private String id;
    private String name;
    private String shortName;
    private String province;
    private String logoUrl;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String address;
    private Long memberCount;
    private Boolean active;
}
