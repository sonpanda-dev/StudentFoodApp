package com.pandafood.dto.menu;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuResponse {
    private String placeId;
    private String placeName;
    private Integer totalCategories;
    private Integer totalItems;
    private List<MenuCategoryWithItemsResponse> categories;
    private List<MenuItemSummaryResponse> uncategorizedItems;
}
