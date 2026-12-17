package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PromotionVoteId implements Serializable {
    private String promoId;
    private String userId;
}
