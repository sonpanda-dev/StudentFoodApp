package com.pandafood.repository;

import com.pandafood.entity.MenuItemVote;
import com.pandafood.entity.MenuItemVoteId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemVoteRepository extends JpaRepository<MenuItemVote, MenuItemVoteId> {

    boolean existsByItemIdAndUserId(String itemId, String userId);

    Optional<MenuItemVote> findByItemIdAndUserId(String itemId, String userId);

    long countByItemId(String itemId);

    @Query("SELECT v.itemId FROM MenuItemVote v WHERE v.userId = :userId AND v.itemId IN :itemIds")
    List<String> findVotedItemIdsByUserIdAndItemIds(
            @Param("userId") String userId,
            @Param("itemIds") List<String> itemIds
    );
}
