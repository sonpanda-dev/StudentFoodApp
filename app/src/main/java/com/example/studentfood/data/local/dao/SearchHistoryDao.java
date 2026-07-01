package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.SearchHistoryEntity;

import java.util.List;

@Dao
public interface SearchHistoryDao {

    // ==========================
    // INSERT
    // ==========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SearchHistoryEntity searchHistory);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SearchHistoryEntity> searchHistories);

    // ==========================
    // UPDATE
    // ==========================

    @Update
    void update(SearchHistoryEntity searchHistory);

    // ==========================
    // DELETE
    // ==========================

    @Delete
    void delete(SearchHistoryEntity searchHistory);

    @Query("DELETE FROM search_history WHERE search_id = :searchId")
    void deleteById(String searchId);

    @Query("DELETE FROM search_history WHERE user_id = :userId")
    void clearUserSearchHistory(String userId);

    // ==========================
    // GET BY ID
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE search_id = :searchId
            LIMIT 1
            """)
    SearchHistoryEntity getById(String searchId);

    // ==========================
    // USER SEARCH HISTORY
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE user_id = :userId
            ORDER BY created_at DESC
            """)
    List<SearchHistoryEntity> getByUserId(String userId);

    // ==========================
    // RECENT SEARCHES
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE user_id = :userId
            ORDER BY created_at DESC
            LIMIT :limit
            """)
    List<SearchHistoryEntity> getRecentSearches(
            String userId,
            int limit
    );

    // ==========================
    // FILTER BY REF TYPE
    // PLACE / POST / MENU_ITEM
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE user_id = :userId
            AND ref_type = :refType
            ORDER BY created_at DESC
            """)
    List<SearchHistoryEntity> getByRefType(
            String userId,
            String refType
    );

    // ==========================
    // FILTER BY SEARCH TYPE
    // KEYWORD / SUGGESTION ...
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE user_id = :userId
            AND search_type = :searchType
            ORDER BY created_at DESC
            """)
    List<SearchHistoryEntity> getBySearchType(
            String userId,
            String searchType
    );

    // ==========================
    // SEARCH BY QUERY
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE [query] LIKE '%' || :keyword || '%'
            ORDER BY created_at DESC
            """)
    List<SearchHistoryEntity> searchByKeyword(
            String keyword
    );

    // ==========================
    // AUTOCOMPLETE SUGGESTION
    // ==========================

    @Query("""
            SELECT DISTINCT [query]
            FROM search_history
            WHERE [query] LIKE :prefix || '%'
            ORDER BY created_at DESC
            LIMIT 10
            """)
    List<String> getSearchSuggestions(
            String prefix
    );

    // ==========================
    // CHECK EXIST
    // ==========================

    @Query("""
            SELECT COUNT(*)
            FROM search_history
            WHERE user_id = :userId
            AND [query] = :query
            """)
    int exists(
            String userId,
            String query
    );

    // ==========================
    // COUNT
    // ==========================

    @Query("""
            SELECT COUNT(*)
            FROM search_history
            WHERE user_id = :userId
            """)
    int countByUserId(
            String userId
    );

    // ==========================
    // LAST SEARCH
    // ==========================

    @Query("""
            SELECT *
            FROM search_history
            WHERE user_id = :userId
            ORDER BY created_at DESC
            LIMIT 1
            """)
    SearchHistoryEntity getLastSearch(
            String userId
    );
}