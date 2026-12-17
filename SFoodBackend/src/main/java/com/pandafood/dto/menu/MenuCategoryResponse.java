package com.pandafood.dto.menu;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryResponse {
    private String categoryId;
    private String placeId;
    private String name;
    private Integer sortOrder;
    private Instant createdAt;
}
