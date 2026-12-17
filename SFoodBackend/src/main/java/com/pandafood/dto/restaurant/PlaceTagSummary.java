package com.pandafood.dto.restaurant;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceTagSummary {
    private String tagId;
    private String name;
    private String groupType;
    private Integer voteCount;
}
