package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.MealReceipt;
import com.example.studentfood.data.repository.MealReceiptRepository;
import java.util.List;

public class GetMealReceiptsUseCase {
    private final MealReceiptRepository repository;

    public GetMealReceiptsUseCase(MealReceiptRepository repository) {
        this.repository = repository;
    }

    public List<MealReceipt> execute(String userId) {
        return repository.getByUserId(userId);
    }
}
