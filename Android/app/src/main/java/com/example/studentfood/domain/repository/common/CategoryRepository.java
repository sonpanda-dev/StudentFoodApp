package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.place.Category;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface CategoryRepository {

    Single<List<Category>> getActive();

    Single<List<Category>> getAll();

    Single<List<Category>> search(String keyword);

    Single<Category> getById(String categoryId);

    Completable insert(Category category);

    Completable update(Category category);

    Completable delete(Category category);
}