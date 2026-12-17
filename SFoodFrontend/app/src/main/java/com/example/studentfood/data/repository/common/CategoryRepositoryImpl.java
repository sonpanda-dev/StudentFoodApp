package com.example.studentfood.data.repository.common;

import android.util.Log;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.CategoryRemoteDataSource;
import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.repository.common.CategoryRepository;
import com.example.studentfood.domain.repository.common.ImageRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class CategoryRepositoryImpl implements CategoryRepository {

    private static final String TAG = "REPO_CAT";

    private final CategoryRemoteDataSource remoteDataSource;
    private final ImageRepository imageRepository;
    private final ConcurrentHashMap<String, Category> categoryCache = new ConcurrentHashMap<>();

    @Inject
    public CategoryRepositoryImpl(
            CategoryRemoteDataSource remoteDataSource,
            ImageRepository imageRepository
    ) {
        this.remoteDataSource = remoteDataSource;
        this.imageRepository = imageRepository;
    }

    @Override
    public Single<List<Category>> getActive() {
        return remoteDataSource.getActiveCategories()
                .map(categories -> {
                    List<Category> safeList = categories != null ? categories : new ArrayList<>();
                    if (!safeList.isEmpty()) {
                        categoryCache.clear();
                        for (Category cat : safeList) {
                            if (cat != null && cat.categoryId != null) {
                                categoryCache.put(cat.categoryId, cat);
                            }
                        }
                    }
                    return safeList;
                })
                .doOnError(throwable -> Log.e(TAG, "Backend lỗi: " + throwable.getMessage()))
                .onErrorResumeNext(throwable -> Single.fromCallable(this::getActiveFromCache))
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main());
    }

    @Override
    public Single<List<Category>> getAll() {
        return getActive();
    }

    private List<Category> getActiveFromCache() {
        List<Category> categories = new ArrayList<>();
        for (Category cat : categoryCache.values()) {
            if (cat != null && cat.isActive) {
                categories.add(cat);
            }
        }
        categories.sort(Comparator.comparingInt(c -> c.sortOrder));
        return categories;
    }

    @Override
    public Single<List<Category>> search(String keyword) {
        Single<List<Category>> source = categoryCache.isEmpty()
                ? remoteDataSource.getActiveCategories()
                        .doOnSuccess(list -> {
                            if (list != null) {
                                for (Category cat : list) {
                                    if (cat != null && cat.categoryId != null) {
                                        categoryCache.put(cat.categoryId, cat);
                                    }
                                }
                            }
                        })
                        .onErrorReturnItem(getActiveFromCache())
                : Single.fromCallable(this::getActiveFromCache);

        return source
                .map(list -> {
                    String query = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
                    List<Category> matched = new ArrayList<>();
                    for (Category cat : list) {
                        if (cat == null) continue;
                        if (query.isEmpty()
                                || (cat.categoryName != null
                                && cat.categoryName.toLowerCase(Locale.ROOT).contains(query))) {
                            matched.add(cat);
                        }
                    }
                    matched.sort(Comparator.comparingInt(c -> c.sortOrder));
                    return matched;
                })
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main());
    }

    @Override
    public Single<Category> getById(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("categoryId is empty"));
        }
        Category cached = categoryCache.get(categoryId);
        if (cached != null) {
            return Single.just(cached)
                    .subscribeOn(AppSchedulers.io())
                    .observeOn(AppSchedulers.main());
        }
        return remoteDataSource.getActiveCategories()
                .map(list -> {
                    if (list != null) {
                        for (Category cat : list) {
                            if (cat != null && cat.categoryId != null) {
                                categoryCache.put(cat.categoryId, cat);
                            }
                        }
                    }
                    Category found = categoryCache.get(categoryId);
                    if (found == null) {
                        throw new NoSuchElementException("Category not found: " + categoryId);
                    }
                    return found;
                })
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main());
    }

    @Override
    public Completable insert(Category category) {
        return Completable.fromAction(() -> {
            if (category == null) return;
            if (category.categoryId == null || category.categoryId.trim().isEmpty()) {
                category.categoryId = UUID.randomUUID().toString();
            }
            categoryCache.put(category.categoryId, category);
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable update(Category category) {
        return insert(category);
    }

    @Override
    public Completable delete(Category category) {
        return Completable.fromAction(() -> {
            if (category != null && category.categoryId != null) {
                categoryCache.remove(category.categoryId);
            }
        }).subscribeOn(AppSchedulers.io());
    }
}
