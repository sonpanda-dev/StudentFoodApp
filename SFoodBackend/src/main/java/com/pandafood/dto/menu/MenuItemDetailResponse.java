package com.pandafood.dto.menu;

import lombok.*;
import java.util.List;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDetailResponse {
    private String itemId;
    private String placeId;
    private String placeName;
    private String categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private List<String> mediaUrls;
    private Double discountPercent;
    private String imageUrl;
    private Integer soldCount;
    private Integer recommendCount;
    private Boolean isSignature;
    private Boolean isRecommended;
    private Boolean isAvailable;
    private Integer sortOrder;
    private Instant createdAt;
}
