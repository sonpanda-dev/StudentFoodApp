package com.example.studentfood.domain.repository.community;

import com.example.studentfood.domain.model.community.CommunityGroup;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

/**
 * Domain repository interface for CommunityGroup operations.
 * Follows clean architecture principles.
 */
public interface CommunityGroupRepository {

    // ========================== READ ==========================

    Single<List<CommunityGroup>> getAllActive();
    
    Single<CommunityGroup> getById(String groupId);
    
    Single<List<CommunityGroup>> search(String query);
    
    Single<List<CommunityGroup>> getByCategory(String category);

    Single<Boolean> toggleMembership(String groupId, String userId);

    Single<List<String>> getJoinedGroupIds(String userId);

    // ========================== WRITE ==========================

    Single<Boolean> insert(CommunityGroup group);
    
    Single<Boolean> insertAll(List<CommunityGroup> groups);
    
    Single<Boolean> update(CommunityGroup group);
    
    Single<Boolean> delete(String groupId);

    // ========================== UPDATE STATS ==========================

    Single<Boolean> updateMemberCount(String groupId, int count);
    
    Single<Boolean> updatePostCount(String groupId, int count);
}
