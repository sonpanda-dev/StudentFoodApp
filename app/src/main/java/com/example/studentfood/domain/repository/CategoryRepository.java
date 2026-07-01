package com.example.studentfood.domain.repository;

import com.example.studentfood.domain.model.Category;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public interface CategoryRepository {
    Single<List<Category>> getActive();

    Single<List<Category>> getAll();

    Single<List<Category>> search(String keyword);
}
