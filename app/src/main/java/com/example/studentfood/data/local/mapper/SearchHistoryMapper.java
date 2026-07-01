package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.SearchHistoryEntity;
import com.example.studentfood.domain.model.SearchHistory;

public class SearchHistoryMapper {

    // ========================== ENTITY -> DOMAIN ==========================

    public static SearchHistory toDomain(SearchHistoryEntity e) {
        if (e == null) return null;

        SearchHistory s = new SearchHistory();

        // ===== Base fields =====
        s.setSearchId(e.getSearchId());
        s.setUserId(e.getUserId());

        // ===== SearchHistory specific fields =====
        s.setRefId(e.getRefId());

        try {
            s.setRefType(
                    e.getRefType() != null
                            ? SearchHistory.RefType.valueOf(e.getRefType())
                            : SearchHistory.RefType.UNKNOWN
            );
        } catch (IllegalArgumentException ex) {
            s.setRefType(SearchHistory.RefType.UNKNOWN);
        }

        s.setQueryText(e.getQueryText());
        s.setSearchType(e.getSearchType());
        s.setCreatedAt(e.getCreatedAt());

        return s;
    }

    // ========================== DOMAIN -> ENTITY ==========================

    public static SearchHistoryEntity toEntity(SearchHistory s) {
        if (s == null) return null;

        SearchHistoryEntity e = new SearchHistoryEntity();

        // ===== Base fields =====
        e.setSearchId(s.getSearchId());
        e.setUserId(s.getUserId());

        // ===== SearchHistory specific fields =====
        e.setRefId(s.getRefId());

        e.setRefType(
                s.getRefType() != null
                        ? s.getRefType().name()
                        : SearchHistory.RefType.UNKNOWN.name()
        );

        e.setQueryText(s.getQueryText());
        e.setSearchType(s.getSearchType());
        e.setCreatedAt(s.getCreatedAt());

        return e;
    }
}