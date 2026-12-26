package com.example.studentfood.feature.home.category

import com.example.studentfood.domain.model.place.CategoryGroup

data class AllCategoriesUiState(
    val isLoading: Boolean = true,
    val groups: List<CategoryGroup> = emptyList(),
    val errorMessage: String? = null
)
