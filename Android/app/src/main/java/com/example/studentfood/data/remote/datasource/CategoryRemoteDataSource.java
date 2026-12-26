package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.mapper.CategoryBackendMapper;
import com.example.studentfood.data.remote.api.CategoryApiService;
import com.example.studentfood.domain.model.place.Category;

import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class CategoryRemoteDataSource {

    private final CategoryApiService categoryApiService;

    @Inject
    public CategoryRemoteDataSource(CategoryApiService categoryApiService) {
        this.categoryApiService = categoryApiService;
    }

    public Single<List<Category>> getActiveCategories() {
        return categoryApiService.getCategories()
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return CategoryBackendMapper.toDomainList(res.getData());
                    }
                    return Collections.<Category>emptyList();
                });
    }
}
