package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.FollowEntity;
import com.example.studentfood.domain.model.Follow;

import java.util.ArrayList;
import java.util.List;

public class FollowMapper {

    public static FollowEntity toEntity(Follow follow) {
        if (follow == null) return null;
        FollowEntity entity = new FollowEntity();
        entity.setFollowerId(follow.getFollowerId());
        entity.setFollowingId(follow.getFollowingId());
        entity.setCreatedAt(follow.getCreatedAt());
        return entity;
    }

    public static Follow toDomain(FollowEntity entity) {
        if (entity == null) return null;
        Follow follow = new Follow();
        follow.setFollowerId(entity.getFollowerId());
        follow.setFollowingId(entity.getFollowingId());
        follow.setCreatedAt(entity.getCreatedAt());
        return follow;
    }

    public static List<Follow> toDomainList(List<FollowEntity> entities) {
        List<Follow> follows = new ArrayList<>();
        if (entities != null) {
            for (FollowEntity entity : entities) {
                follows.add(toDomain(entity));
            }
        }
        return follows;
    }
}
