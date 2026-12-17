package com.pandafood.dto.menu;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemSummaryResponse {
    private String itemId;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Double discountPercent;
    private String imageUrl;
    private Integer soldCount;
    private Integer recommendCount;
    private Boolean isSignature;
    private Boolean isRecommended;
    private Boolean isAvailable;
    private Integer sortOrder;
}
