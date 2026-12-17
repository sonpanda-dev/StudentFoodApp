package com.pandafood.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeetupParticipantId implements Serializable {
    private String meetupId;
    private String userId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MeetupParticipantId)) return false;
        MeetupParticipantId that = (MeetupParticipantId) o;
        return Objects.equals(meetupId, that.meetupId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(meetupId, userId);
    }
}
