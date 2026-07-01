package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.repository.CategoryRepository;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public class GetCategoriesUseCase {
    private final CategoryRepository categoryRepository;

    public GetCategoriesUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Single<List<Category>> execute() {
        return categoryRepository.getActive();
    }
}
