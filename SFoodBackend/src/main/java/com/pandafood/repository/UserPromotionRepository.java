package com.pandafood.repository;

import com.pandafood.entity.UserPromotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPromotionRepository extends JpaRepository<UserPromotion, String> {

    Optional<UserPromotion> findByPromotionPromoIdAndUserUserId(String promoId, String userId);

    List<UserPromotion> findByUserUserIdOrderByClaimedAtDesc(String userId);

    List<UserPromotion> findByUserUserIdAndStatusOrderByClaimedAtDesc(String userId, String status);

    long countByPromotionPromoId(String promoId);

    @Query("SELECT up.promotion.promoId FROM UserPromotion up WHERE up.user.userId = :userId AND up.promotion.promoId IN :promoIds")
    List<String> findSavedPromoIdsByUserIdAndPromoIds(@Param("userId") String userId, @Param("promoIds") Collection<String> promoIds);
}
