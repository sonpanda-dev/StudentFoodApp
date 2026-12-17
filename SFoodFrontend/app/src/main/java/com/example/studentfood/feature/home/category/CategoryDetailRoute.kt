package com.example.studentfood.feature.home.category

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.header.location.LocationViewModel

@Composable
fun CategoryDetailRoute(
    viewModel: CategoryDetailViewModel,
    locationViewModel: LocationViewModel,
    categoryId: String?,
    categoryName: String?,
    searchQuery: String?,
    onBack: () -> Unit,
    onOpenAdvancedFilter: (CategoryFilter) -> Unit,
    onPlaceClick: (Place, Double, Double) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedLatLng by remember(locationViewModel) {
        locationViewModel.getSelectedLatLng().asFlow()
    }.collectAsState(initial = locationViewModel.getSelectedLatLng().value)

    LaunchedEffect(categoryId, categoryName, searchQuery) {
        viewModel.init(categoryId, categoryName, searchQuery)
    }

    LaunchedEffect(selectedLatLng) {
        selectedLatLng?.let { viewModel.updateLocation(it) }
    }

    val userLat = selectedLatLng?.latitude ?: locationViewModel.currentLatLng?.latitude ?: 0.0
    val userLng = selectedLatLng?.longitude ?: locationViewModel.currentLatLng?.longitude ?: 0.0

    CategoryDetailScreen(
        uiState = uiState,
        userLat = userLat,
        userLng = userLng,
        onBack = onBack,
        onOpenAdvancedFilter = { onOpenAdvancedFilter(uiState.filter) },
        onMutateFilter = viewModel::mutateFilter,
        onRetry = viewModel::reload,
        onPlaceClick = { place -> onPlaceClick(place, userLat, userLng) }
    )
}
