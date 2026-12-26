package com.example.studentfood.feature.home.header.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.PlaceUiMapper

@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onNavigateToSearchResult: (query: String) -> Unit,
    onNavigateToCategory: (Category) -> Unit,
    locationViewModel: LocationViewModel? = null,
    onNavigateToPlaceDetail: (Place, Double, Double) -> Unit = { _, _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()

    if (locationViewModel != null) {
        val selectedLatLng by remember(locationViewModel) {
            locationViewModel.getSelectedLatLng().asFlow()
        }.collectAsState(initial = locationViewModel.getSelectedLatLng().value ?: locationViewModel.currentLatLng)

        LaunchedEffect(selectedLatLng) {
            val loc = selectedLatLng ?: return@LaunchedEffect
            viewModel.updateLocation(loc.latitude, loc.longitude)
        }
    }

    SearchScreen(
        uiState = uiState,
        onBack = onBack,
        onQueryChange = viewModel::onQueryChanged,
        onSubmitSearch = { query ->
            val trimmed = query.trim()
            if (trimmed.isNotEmpty()) {
                viewModel.saveSearch(trimmed)
                onNavigateToSearchResult(trimmed)
            }
        },
        onHistoryClick = { query ->
            viewModel.saveSearch(query)
            onNavigateToSearchResult(query)
        },
        onFillSuggestionClick = viewModel::onQueryChanged,
        onDeleteHistoryClick = viewModel::deleteHistory,
        onClearAllHistoryClick = viewModel::clearAllHistory,
        onTrendingClick = { keyword ->
            viewModel.saveSearch(keyword)
            onNavigateToSearchResult(keyword)
        },
        onCategoryClick = onNavigateToCategory,
        onFeaturedDishClick = { dish ->
            val dishName = dish.name.trim()
            if (dishName.isNotEmpty()) {
                viewModel.saveSearch(dishName)
            }
            if (dish.placeId.isNotBlank()) {
                val targetPlace = Place().apply {
                    placeId = dish.placeId
                    name = dish.placeName.ifBlank { dishName }
                }
                onNavigateToPlaceDetail(targetPlace, uiState.userLat, uiState.userLng)
            } else if (dishName.isNotEmpty()) {
                onNavigateToSearchResult(dishName)
            }
        },
        onPlaceClick = { place ->
            val name = PlaceUiMapper.getName(place).takeIf { it.isNotBlank() } ?: uiState.query.trim()
            if (name.isNotBlank()) {
                viewModel.saveSearch(name)
            }
            onNavigateToPlaceDetail(place, uiState.userLat, uiState.userLng)
        }
    )
}
