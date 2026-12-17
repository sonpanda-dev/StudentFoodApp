package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MenuItemVoteId implements Serializable {
    private String itemId;
    private String userId;
}
