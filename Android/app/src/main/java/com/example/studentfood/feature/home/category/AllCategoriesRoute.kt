package com.example.studentfood.feature.home.category

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.studentfood.domain.model.place.Category

@Composable
fun AllCategoriesRoute(
    viewModel: AllCategoriesViewModel,
    initialTabIndex: Int,
    onBack: () -> Unit,
    onCategoryClick: (Category) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AllCategoriesScreen(
        uiState = uiState,
        initialTabIndex = initialTabIndex,
        onBack = onBack,
        onRefresh = viewModel::loadCategoryGroups,
        onCategoryClick = onCategoryClick
    )
}
