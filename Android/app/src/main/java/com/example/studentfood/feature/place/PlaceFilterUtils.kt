package com.example.studentfood.feature.place

import androidx.annotation.IdRes
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place.PlaceType

/**
 * Tiện ích ánh xạ bộ lọc [PlaceType] sang tiêu đề mục hiển thị và ID chip tương ứng.
 */
object PlaceFilterUtils {
    @IdRes
    fun getChipIdForFilter(filter: PlaceType?): Int {
        if (filter == null) return R.id.chipAll
        return when (filter) {
            PlaceType.RESTAURANT, PlaceType.CANTEEN -> R.id.chipRestaurant
            PlaceType.CAFE -> R.id.chipCafe
            PlaceType.FAST_FOOD, PlaceType.STREET_FOOD -> R.id.chipFastFood
            PlaceType.MARKET, PlaceType.SUPERMARKET, PlaceType.CONVENIENCE, PlaceType.BAKERY -> R.id.chipMarket
            else -> R.id.chipAll
        }
    }

    fun getSectionTitleForFilter(filter: PlaceType?): String {
        return when (getChipIdForFilter(filter)) {
            R.id.chipRestaurant -> "Cơm & Món chính gần đây"
            R.id.chipCafe -> "Trà sữa & Cà phê gần đây"
            R.id.chipFastFood -> "Ăn vặt & Fastfood gần đây"
            R.id.chipMarket -> "Tiện lợi & Siêu thị gần đây"
            else -> "Quán xá gần đây"
        }
    }
}
