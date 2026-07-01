package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.SearchHistoryDao;
import com.example.studentfood.data.local.entity.SearchHistoryEntity;
import com.example.studentfood.data.local.mapper.SearchHistoryMapper;
import com.example.studentfood.domain.model.SearchHistory;

import java.util.ArrayList;
import java.util.List;

public class SearchHistoryRepository {

    private final SearchHistoryDao searchHistoryDao;

    public SearchHistoryRepository(SearchHistoryDao searchHistoryDao) {
        this.searchHistoryDao = searchHistoryDao;
    }

    // ==========================
    // INSERT
    // ==========================

    public void insert(SearchHistory searchHistory) {
        searchHistoryDao.insert(
                SearchHistoryMapper.toEntity(searchHistory)
        );
    }

    public void insertAll(List<SearchHistory> searchHistories) {

        List<SearchHistoryEntity> entities = new ArrayList<>();

        for (SearchHistory history : searchHistories) {
            entities.add(
                    SearchHistoryMapper.toEntity(history)
            );
        }

        searchHistoryDao.insertAll(entities);
    }

    // ==========================
    // UPDATE
    // ==========================

    public void update(SearchHistory searchHistory) {
        searchHistoryDao.update(
                SearchHistoryMapper.toEntity(searchHistory)
        );
    }

    // ==========================
    // DELETE
    // ==========================

    public void delete(SearchHistory searchHistory) {
        searchHistoryDao.delete(
                SearchHistoryMapper.toEntity(searchHistory)
        );
    }

    public void deleteById(String searchId) {
        searchHistoryDao.deleteById(searchId);
    }

    public void clearUserSearchHistory(String userId) {
        searchHistoryDao.clearUserSearchHistory(userId);
    }

    // ==========================
    // GET BY ID
    // ==========================

    public SearchHistory getById(String searchId) {

        SearchHistoryEntity entity =
                searchHistoryDao.getById(searchId);

        return SearchHistoryMapper.toDomain(entity);
    }

    // ==========================
    // USER HISTORY
    // ==========================

    public List<SearchHistory> getByUserId(String userId) {

        List<SearchHistoryEntity> entities =
                searchHistoryDao.getByUserId(userId);

        List<SearchHistory> result =
                new ArrayList<>();

        for (SearchHistoryEntity entity : entities) {
            result.add(
                    SearchHistoryMapper.toDomain(entity)
            );
        }

        return result;
    }

    // ==========================
    // RECENT SEARCHES
    // ==========================

    public List<SearchHistory> getRecentSearches(
            String userId,
            int limit
    ) {

        List<SearchHistoryEntity> entities =
                searchHistoryDao.getRecentSearches(
                        userId,
                        limit
                );

        List<SearchHistory> result =
                new ArrayList<>();

        for (SearchHistoryEntity entity : entities) {
            result.add(
                    SearchHistoryMapper.toDomain(entity)
            );
        }

        return result;
    }

    // ==========================
    // REF TYPE
    // ==========================

    public List<SearchHistory> getByRefType(
            String userId,
            SearchHistory.RefType refType
    ) {

        List<SearchHistoryEntity> entities =
                searchHistoryDao.getByRefType(
                        userId,
                        refType.name()
                );

        List<SearchHistory> result =
                new ArrayList<>();

        for (SearchHistoryEntity entity : entities) {
            result.add(
                    SearchHistoryMapper.toDomain(entity)
            );
        }

        return result;
    }

    // ==========================
    // SEARCH TYPE
    // ==========================

    public List<SearchHistory> getBySearchType(
            String userId,
            String searchType
    ) {

        List<SearchHistoryEntity> entities =
                searchHistoryDao.getBySearchType(
                        userId,
                        searchType
                );

        List<SearchHistory> result =
                new ArrayList<>();

        for (SearchHistoryEntity entity : entities) {
            result.add(
                    SearchHistoryMapper.toDomain(entity)
            );
        }

        return result;
    }

    // ==========================
    // SEARCH KEYWORD
    // ==========================

    public List<SearchHistory> searchByKeyword(
            String keyword
    ) {

        List<SearchHistoryEntity> entities =
                searchHistoryDao.searchByKeyword(keyword);

        List<SearchHistory> result =
                new ArrayList<>();

        for (SearchHistoryEntity entity : entities) {
            result.add(
                    SearchHistoryMapper.toDomain(entity)
            );
        }

        return result;
    }

    // ==========================
    // AUTOCOMPLETE
    // ==========================

    public List<String> getSearchSuggestions(
            String prefix
    ) {
        return searchHistoryDao.getSearchSuggestions(prefix);
    }

    // ==========================
    // EXISTS
    // ==========================

    public boolean exists(
            String userId,
            String query
    ) {
        return searchHistoryDao.exists(
                userId,
                query
        ) > 0;
    }

    // ==========================
    // COUNT
    // ==========================

    public int countByUserId(
            String userId
    ) {
        return searchHistoryDao.countByUserId(userId);
    }

    // ==========================
    // LAST SEARCH
    // ==========================

    public SearchHistory getLastSearch(
            String userId
    ) {

        SearchHistoryEntity entity =
                searchHistoryDao.getLastSearch(userId);

        return SearchHistoryMapper.toDomain(entity);
    }

    public void saveSearchHistory(SearchHistory history) {
        insert(history);
    }

    public void deleteHistoryById(int id) {
        deleteById(String.valueOf(id));
    }

    public void clearAllHistory(String userId) {
        clearUserSearchHistory(userId);
    }

    public List<com.example.studentfood.domain.model.Category> getAllCategories() {
        return new ArrayList<>();
    }
}