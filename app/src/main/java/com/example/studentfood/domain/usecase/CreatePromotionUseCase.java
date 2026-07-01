package com.example.studentfood.domain.usecase;

import com.example.studentfood.data.repository.PromotionRepository;
import com.example.studentfood.domain.model.Promotion;

import io.reactivex.rxjava3.core.Single;

public class CreatePromotionUseCase {
    private final PromotionRepository promotionRepository;

    public CreatePromotionUseCase(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    public Single<Boolean> execute(Promotion promotion) {
        return Single.fromCallable(() -> {
            try {
                promotionRepository.insert(promotion);
                return true;
            } catch (Exception e) {
                return false;
            }
        });
    }

    public Single<Boolean> isDuplicateCode(String code) {
        return Single.fromCallable(() -> {
            Promotion existing = promotionRepository.getPromotionByCode(code);
            return existing != null && existing.isActive();
        });
    }
}
