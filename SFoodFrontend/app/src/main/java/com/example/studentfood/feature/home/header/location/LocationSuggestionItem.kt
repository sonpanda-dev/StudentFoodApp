package com.example.studentfood.feature.home.header.location

import com.google.android.gms.maps.model.LatLng
import java.util.Objects

/**
 * Model đại diện cho một mục gợi ý địa điểm trong thanh tìm kiếm vị trí.
 * Hỗ trợ 3 tầng: Trường đại học (UNIVERSITY), Địa chỉ đường phố (ADDRESS), Lịch sử tìm kiếm (HISTORY).
 */
class LocationSuggestionItem(
    @JvmField val title: String,
    val subtitle: String,
    @JvmField val fullAddress: String,
    @JvmField val latLng: LatLng?,
    val type: Type
) {
    enum class Type {
        HISTORY,
        UNIVERSITY,
        ADDRESS
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val that = o as LocationSuggestionItem
        return fullAddress == that.fullAddress && type == that.type
    }

    override fun hashCode(): Int {
        return Objects.hash(fullAddress, type)
    }
}
