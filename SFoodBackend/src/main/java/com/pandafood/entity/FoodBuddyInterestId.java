package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FoodBuddyInterestId implements Serializable {
    private String requestId;
    private String userId;
}
