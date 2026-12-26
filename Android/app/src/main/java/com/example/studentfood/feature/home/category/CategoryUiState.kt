package com.example.studentfood.feature.home.category

import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place

data class CategoryUiState(
    val isLoading: Boolean = true,
    val places: List<Place> = emptyList(),
    val error: String? = null,
    val filter: CategoryFilter = CategoryFilter(),
    val searchQuery: String? = null,
    val categoryName: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && places.isEmpty()

    val hasActiveFilter: Boolean
        get() = !filter.isDefault || filter.isAirConditionerOnly || filter.isFreeParkingOnly || filter.isQrPaymentOnly
}
