package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PlaceCategoryId implements Serializable {
    private String placeId;
    private String categoryId;
}
