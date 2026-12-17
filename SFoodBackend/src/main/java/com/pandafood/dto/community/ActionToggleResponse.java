package com.pandafood.dto.community;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActionToggleResponse {

    private Boolean isLiked;
    private Integer likeCount;

    private Boolean isSaved;
    private Integer saveCount;

    private Boolean isInterested;
    private Integer interestedCount;

    private Boolean isJoined;
    private Integer memberCount;
}
