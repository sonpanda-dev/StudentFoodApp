package com.pandafood.dto.community;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareResponse {

    private String shareUrl;
    private Integer shareCount;
}
