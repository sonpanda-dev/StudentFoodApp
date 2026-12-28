package com.example.studentfood.feature.home.compare

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun DishComparisonRoute(
    viewModel: DishComparisonViewModel,
    initialQuery: String?,
    userLat: Double?,
    userLng: Double?,
    areaLabel: String?,
    onBack: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(initialQuery, userLat, userLng, areaLabel) {
        viewModel.initialize(initialQuery, userLat, userLng, areaLabel)
    }

    DishComparisonScreen(
        uiState = uiState,
        onBackClick = onBack,
        onInputChange = viewModel::onInputChange,
        onSubmitQuery = viewModel::submitQuery,
        onSelectRadius = viewModel::selectRadius,
        onSelectSort = viewModel::selectSort,
        onTogglePin = viewModel::togglePinPlace,
        onPinTopThree = viewModel::pinTopThree,
        onClearPins = viewModel::clearPins,
        onOpenPlaceDetail = onOpenPlaceDetail
    )
}
