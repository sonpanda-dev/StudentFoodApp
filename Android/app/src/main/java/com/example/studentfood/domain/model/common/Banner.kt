package com.example.studentfood.domain.model.common

/**
 * Domain model đại diện cho một banner quảng bá trên màn hình Trang chủ.
 */
data class Banner(
    val id: String,
    val title: String? = null,
    val imageUrl: String,
    val actionTarget: String? = null,
    val sortOrder: Int = 0
)
