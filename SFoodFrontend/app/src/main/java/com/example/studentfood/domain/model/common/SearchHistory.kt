package com.example.studentfood.domain.model.common

import java.io.Serializable

/**
 * Model SearchHistory: Lưu lịch sử tìm kiếm của người dùng.
 */
class SearchHistory : Serializable {
    // 1. Định nghĩa Enum ngay trong lớp
    enum class RefType {
        PLACE,
        POST,
        MENU_ITEM,
        UNKNOWN // Giá trị mặc định nếu không xác định được kiểu
    }

    var searchId: String? = null
        private set
    var userId: String? = null
        private set
    var refId: String? = null // ID đối tượng nếu người dùng click vào kết quả cụ thể
        private set
    var refType: RefType? = null // Loại đối tượng (PLACE, POST, MENU_ITEM...)
        private set
    var queryText: String? = null // Nội dung tìm kiếm
        private set
    var searchType: String? = null // Loại tìm kiếm (Gợi ý, Từ khóa,...)
        private set
    var createdAt: Long
        private set

    init {
        this.createdAt = System.currentTimeMillis()
    }

    fun setSearchId(searchId: String?): SearchHistory {
        this.searchId = searchId
        return this
    }

    fun setUserId(userId: String?): SearchHistory {
        this.userId = userId
        return this
    }

    fun setRefId(refId: String?): SearchHistory {
        this.refId = refId
        return this
    }

    fun setRefType(refType: RefType?): SearchHistory {
        this.refType = refType
        return this
    }

    fun setQueryText(queryText: String?): SearchHistory {
        this.queryText = queryText
        return this
    }

    fun setSearchType(searchType: String?): SearchHistory {
        this.searchType = searchType
        return this
    }

    fun setCreatedAt(createdAt: Long): SearchHistory {
        this.createdAt = createdAt
        return this
    }

    fun setTimestamp(timestamp: Long): SearchHistory {
        this.createdAt = timestamp
        return this
    }
}
