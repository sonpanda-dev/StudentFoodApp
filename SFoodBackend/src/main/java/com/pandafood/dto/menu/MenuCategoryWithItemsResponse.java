package com.pandafood.dto.menu;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryWithItemsResponse {
    private String categoryId;
    private String name;
    private Integer sortOrder;
    private List<MenuItemSummaryResponse> items;
}
