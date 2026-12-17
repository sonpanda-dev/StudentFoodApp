package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FoodieSquadMemberId implements Serializable {
    private String squadId;
    private String userId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FoodieSquadMemberId)) return false;
        FoodieSquadMemberId that = (FoodieSquadMemberId) o;
        return Objects.equals(squadId, that.squadId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(squadId, userId);
    }
}
