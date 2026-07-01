package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.CommunityGroupEntity;
import com.example.studentfood.domain.model.CommunityGroup;

public class CommunityGroupMapper {

    public static CommunityGroup toDomain(CommunityGroupEntity e) {
        if (e == null) return null;

        CommunityGroup g = new CommunityGroup();
        g.setGroupId(e.getGroupId());
        g.setUserId(e.getUserId());
        g.setGroupName(e.getGroupName());
        g.setDescription(e.getDescription());
        g.setCoverImageUrl(e.getCoverImageUrl());
        g.setActive(e.isActive());
        g.setMemberCount(e.getMemberCount());
        g.setPostCount(e.getPostCount());
        g.setCategory(e.getCategory());
        g.setCreatedAt(e.getCreatedAt());
        g.setUpdatedAt(e.getUpdatedAt());

        return g;
    }

    public static CommunityGroupEntity toEntity(CommunityGroup g) {
        if (g == null) return null;

        CommunityGroupEntity e = new CommunityGroupEntity();
        e.setGroupId(g.getGroupId());
        e.setUserId(g.getUserId());
        e.setGroupName(g.getGroupName());
        e.setDescription(g.getDescription());
        e.setCoverImageUrl(g.getCoverImageUrl());
        e.setActive(g.isActive());
        e.setMemberCount(g.getMemberCount());
        e.setPostCount(g.getPostCount());
        e.setCategory(g.getCategory());
        e.setCreatedAt(g.getCreatedAt());
        e.setUpdatedAt(g.getUpdatedAt());

        return e;
    }
}
