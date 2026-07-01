package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.CommunityGroupDao;
import com.example.studentfood.data.local.entity.CommunityGroupEntity;
import com.example.studentfood.data.local.mapper.CommunityGroupMapper;
import com.example.studentfood.domain.model.CommunityGroup;

import java.util.ArrayList;
import java.util.List;

public class CommunityGroupRepository {

    private final CommunityGroupDao communityGroupDao;

    public CommunityGroupRepository(CommunityGroupDao communityGroupDao) {
        this.communityGroupDao = communityGroupDao;
    }

    // ========================== WRITE ==========================

    public void insert(CommunityGroup group) {
        communityGroupDao.insert(CommunityGroupMapper.toEntity(group));
    }

    public void insertAll(List<CommunityGroup> groups) {
        List<CommunityGroupEntity> entities = new ArrayList<>();
        for (CommunityGroup g : groups) {
            entities.add(CommunityGroupMapper.toEntity(g));
        }
        communityGroupDao.insertAll(entities);
    }

    public void update(CommunityGroup group) {
        communityGroupDao.update(CommunityGroupMapper.toEntity(group));
    }

    public void delete(String groupId) {
        communityGroupDao.deleteById(groupId);
    }

    // ========================== READ ==========================

    public CommunityGroup getById(String groupId) {
        return CommunityGroupMapper.toDomain(communityGroupDao.getById(groupId));
    }

    public List<CommunityGroup> getAllActive() {
        return mapList(communityGroupDao.getAllActive());
    }

    public List<CommunityGroup> search(String query) {
        return mapList(communityGroupDao.searchGroups(query));
    }

    public List<CommunityGroup> getByCategory(String category) {
        return mapList(communityGroupDao.getByCategory(category));
    }

    // ========================== UPDATES ==========================

    public void updateMemberCount(String groupId, int count) {
        communityGroupDao.updateMemberCount(groupId, count);
    }

    public void updatePostCount(String groupId, int count) {
        communityGroupDao.updatePostCount(groupId, count);
    }

    // ========================== HELPER ==========================

    private List<CommunityGroup> mapList(List<CommunityGroupEntity> entities) {
        List<CommunityGroup> result = new ArrayList<>();
        if (entities == null) return result;

        for (CommunityGroupEntity e : entities) {
            result.add(CommunityGroupMapper.toDomain(e));
        }
        return result;
    }
}
