package com.pandafood.repository;

import com.pandafood.entity.PromotionVote;
import com.pandafood.entity.PromotionVoteId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionVoteRepository extends JpaRepository<PromotionVote, PromotionVoteId> {

    Optional<PromotionVote> findByPromoIdAndUserId(String promoId, String userId);

    List<PromotionVote> findByUserIdAndPromoIdIn(String userId, Collection<String> promoIds);

    long countByPromoIdAndVoteType(String promoId, String voteType);
}
