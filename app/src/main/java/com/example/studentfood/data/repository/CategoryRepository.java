package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.CategoryEntity;
import com.example.studentfood.data.local.mapper.CategoryMapper;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class CategoryRepository implements com.example.studentfood.domain.repository.CategoryRepository {

    private final AppDatabase database;
    private final ImageRepository imageRepository;
    private final ExecutorService executorService;

    private static CategoryRepository instance;

    public static CategoryRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CategoryRepository(context);
        }
        return instance;
    }

    public CategoryRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.imageRepository = new ImageRepository(context);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    @Override
    public Single<List<Category>> getAll() {
        return database.categoryDao().getAll().map(entities -> {
            List<Category> result = new ArrayList<>();
            for (CategoryEntity entity : entities) {
                Category category = CategoryMapper.toDomain(entity);
                List<Image> images = imageRepository.attachImages(entity.getCategoryId(), Image.RefType.CATEGORY);
                applyImages(category, images);
                result.add(category);
            }
            return result;
        });
    }

    @Override
    public Single<List<Category>> getActive() {
        return database.categoryDao().getActive().map(entities -> {
            List<Category> result = new ArrayList<>();
            for (CategoryEntity entity : entities) {
                Category category = CategoryMapper.toDomain(entity);
                List<Image> images = imageRepository.attachImages(entity.getCategoryId(), Image.RefType.CATEGORY);
                applyImages(category, images);
                result.add(category);
            }
            return result;
        });
    }

    @Override
    public Single<List<Category>> search(String keyword) {
        return database.categoryDao().searchByName(keyword).map(entities -> {
            List<Category> result = new ArrayList<>();
            for (CategoryEntity entity : entities) {
                Category category = CategoryMapper.toDomain(entity);
                List<Image> images = imageRepository.attachImages(entity.getCategoryId(), Image.RefType.CATEGORY);
                applyImages(category, images);
                result.add(category);
            }
            return result;
        });
    }

    public Single<Category> getById(String categoryId) {
        return database.categoryDao().getById(categoryId).map(entity -> {
            Category category = CategoryMapper.toDomain(entity);
            List<Image> images = imageRepository.attachImages(categoryId, Image.RefType.CATEGORY);
            applyImages(category, images);
            return category;
        });
    }

    public Completable insert(Category category) {
        return database.categoryDao().insert(CategoryMapper.toEntity(category));
    }

    public Completable update(Category category) {
        return database.categoryDao().update(CategoryMapper.toEntity(category));
    }

    public Completable delete(Category category) {
        return database.categoryDao().delete(CategoryMapper.toEntity(category))
                .andThen(Completable.fromAction(() -> imageRepository.deleteByRef(category.getCategoryId(), Image.RefType.CATEGORY)));
    }

    private void applyImages(Category category, List<Image> images) {
        if (images == null || images.isEmpty()) return;
        category.setCategoryIcon(images.get(0));
        for (Image img : images) {
            if (img.isPrimary()) {
                category.setCategoryImage(img);
                return;
            }
        }
        category.setCategoryImage(images.get(0));
    }
}
