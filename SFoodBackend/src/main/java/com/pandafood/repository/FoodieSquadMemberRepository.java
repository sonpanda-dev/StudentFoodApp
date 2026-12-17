package com.pandafood.repository;

import com.pandafood.entity.FoodieSquadMember;
import com.pandafood.entity.FoodieSquadMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodieSquadMemberRepository extends JpaRepository<FoodieSquadMember, FoodieSquadMemberId> {

    List<FoodieSquadMember> findBySquadId(String squadId);

    boolean existsBySquadIdAndUserId(String squadId, String userId);

    Optional<FoodieSquadMember> findBySquadIdAndUserId(String squadId, String userId);

    void deleteBySquadIdAndUserId(String squadId, String userId);

    int countBySquadId(String squadId);

    List<FoodieSquadMember> findByUserId(String userId);
}
