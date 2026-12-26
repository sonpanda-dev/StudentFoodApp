package com.example.studentfood.domain.model.common

import com.example.studentfood.domain.model.place.MenuItem

/**
 * Một dòng gợi ý: món + quán + khoảng cách (đã format).
 */
class WeatherFoodSuggestionItem(
    @JvmField val menuItem: MenuItem?,
    restaurantName: String?,
    distanceLabel: String?
) {
    @JvmField
    val restaurantName: String
    @JvmField
    val distanceLabel: String

    init {
        this.restaurantName = if (restaurantName != null) restaurantName else "Quán"
        this.distanceLabel = if (distanceLabel != null) distanceLabel else "--"
    }

    val restaurantId: String?
        get() = if (menuItem != null) menuItem.placeId else ""
}
