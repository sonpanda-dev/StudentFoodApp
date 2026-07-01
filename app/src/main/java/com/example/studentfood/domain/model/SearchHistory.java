package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model SearchHistory: Lưu lịch sử tìm kiếm của người dùng.
 */
public class SearchHistory implements Serializable {
    // 1. Định nghĩa Enum ngay trong lớp
    public enum RefType {
        PLACE,
        POST,
        MENU_ITEM,
        UNKNOWN // Giá trị mặc định nếu không xác định được kiểu
    }
    private String searchId;
    private String userId;
    private String refId;      // ID đối tượng nếu người dùng click vào kết quả cụ thể
    private RefType refType;    // Loại đối tượng (PLACE, POST, MENU_ITEM...)
    private String queryText;  // Nội dung tìm kiếm
    private String searchType; // Loại tìm kiếm (Gợi ý, Từ khóa,...)
    private long createdAt;

    public SearchHistory() {
        this.createdAt = System.currentTimeMillis();
    }

    public String getSearchId() { return searchId; }
    public SearchHistory setSearchId(String searchId) { this.searchId = searchId; return this; }

    public String getUserId() { return userId; }
    public SearchHistory setUserId(String userId) { this.userId = userId; return this; }

    public String getRefId() { return refId; }
    public SearchHistory setRefId(String refId) { this.refId = refId; return this; }

    public RefType getRefType() { return refType; }
    public SearchHistory setRefType(RefType refType) { this.refType = refType; return this; }

    public String getQueryText() { return queryText; }
    public SearchHistory setQueryText(String queryText) { this.queryText = queryText; return this; }

    public String getSearchType() { return searchType; }
    public SearchHistory setSearchType(String searchType) { this.searchType = searchType; return this; }

    public long getCreatedAt() { return createdAt; }
    public SearchHistory setCreatedAt(long createdAt) { this.createdAt = createdAt; return this; }

    public SearchHistory setTimestamp(long timestamp) {
        this.createdAt = timestamp;
        return this;
    }
}
