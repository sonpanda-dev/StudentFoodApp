package com.example.studentfood.feature.home.header.search

import com.example.studentfood.domain.model.common.SearchHistory
import com.example.studentfood.domain.model.common.TrendingDish
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place

val DEFAULT_TRENDING_SEARCH_KEYWORDS = listOf(
    "Cơm tấm",
    "Bún đậu",
    "Trà sữa",
    "Cà phê",
    "Phở bò",
    "Bánh mì",
    "Ăn vặt",
    "Lẩu nướng"
)

data class SearchUiState(
    val query: String = "",
    val history: List<SearchHistory> = emptyList(),
    val trendingKeywords: List<String> = DEFAULT_TRENDING_SEARCH_KEYWORDS,
    val categories: List<Category> = emptyList(),
    val isCategoriesLoading: Boolean = true,
    val featuredDishes: List<TrendingDish> = emptyList(),
    val isFeaturedDishesLoading: Boolean = true,
    val matchedHistory: List<String> = emptyList(),
    val matchedCategories: List<Category> = emptyList(),
    val suggestedPlaces: List<Place> = emptyList(),
    val isSearchingPlaces: Boolean = false,
    val hasSearchedLive: Boolean = false,
    val userLat: Double = 0.0,
    val userLng: Double = 0.0
)
