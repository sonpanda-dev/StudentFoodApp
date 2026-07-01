package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.CategoryEntity;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Dao
public interface CategoryDao {

    // ================= INSERT =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insert(CategoryEntity category);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insertAll(List<CategoryEntity> categories);

    // ================= READ =================

    @Query("SELECT * FROM categories")
    Single<List<CategoryEntity>> getAll();

    @Query("SELECT * FROM categories WHERE categoryId = :categoryId LIMIT 1")
    Single<CategoryEntity> getById(String categoryId);

    @Query("SELECT * FROM categories WHERE categoryName = :name LIMIT 1")
    Single<CategoryEntity> getByName(String name);

    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC")
    Single<List<CategoryEntity>> getActive();

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    Single<List<CategoryEntity>> getAllOrderBySort();

    @Query("SELECT * FROM categories WHERE isActive = 1")
    Single<List<CategoryEntity>> getAllActive();

    @Query("SELECT COUNT(*) FROM categories")
    Single<Integer> count();

    @Query("SELECT EXISTS(SELECT 1 FROM categories WHERE categoryName = :name)")
    Single<Boolean> existsByName(String name);

    // ================= SEARCH =================

    @Query("SELECT * FROM categories WHERE categoryName LIKE '%' || :keyword || '%'")
    Single<List<CategoryEntity>> searchByName(String keyword);

    // ================= UPDATE =================

    @Update
    Completable update(CategoryEntity category);

    @Query("UPDATE categories SET isActive = :isActive WHERE categoryId = :categoryId")
    Completable updateStatus(String categoryId, boolean isActive);

    @Query("UPDATE categories SET sortOrder = :sortOrder WHERE categoryId = :categoryId")
    Completable updateSortOrder(String categoryId, int sortOrder);

    // ================= DELETE =================

    @Delete
    Completable delete(CategoryEntity category);

    @Query("DELETE FROM categories WHERE categoryId = :categoryId")
    Completable deleteById(String categoryId);

    @Query("DELETE FROM categories")
    Completable deleteAll();
}