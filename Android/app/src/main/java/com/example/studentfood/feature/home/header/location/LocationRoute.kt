package com.example.studentfood.feature.home.header.location

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.core.location.GeocodingHelper
import com.google.android.gms.maps.model.LatLng

@Composable
fun LocationRoute(
    locationViewModel: LocationViewModel,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
    onLocationConfirmed: (address: String, latLng: LatLng?) -> Unit
) {
    val context = LocalContext.current
    val geocodingHelper = remember(context) { GeocodingHelper(context) }

    var query by rememberSaveable { mutableStateOf("") }
    var isResolving by remember { mutableStateOf(false) }

    val rawSuggestions by remember(locationViewModel) {
        locationViewModel.getSuggestions().asFlow()
    }.collectAsState(initial = locationViewModel.getSuggestions().value)

    val suggestions = remember(rawSuggestions) {
        rawSuggestions.orEmpty().filterNotNull()
    }

    LaunchedEffect(Unit) {
        locationViewModel.loadHistorySuggestions()
    }

    DisposableEffect(geocodingHelper) {
        onDispose { geocodingHelper.clear() }
    }

    fun resolveAndReturn(address: String) {
        isResolving = true
        geocodingHelper.getLatLngFromAddress(address) { latLng ->
            isResolving = false
            if (latLng != null) {
                locationViewModel.saveToHistory(address, latLng.latitude, latLng.longitude)
            }
            onLocationConfirmed(address, latLng)
        }
    }

    fun selectSuggestion(item: LocationSuggestionItem) {
        val latLng = item.latLng
        if (latLng != null) {
            locationViewModel.saveToHistory(item.fullAddress, latLng.latitude, latLng.longitude)
            onLocationConfirmed(item.fullAddress, latLng)
        } else {
            resolveAndReturn(item.fullAddress)
        }
    }

    LocationScreen(
        uiState = LocationUiState(
            query = query,
            suggestions = suggestions,
            isResolving = isResolving
        ),
        onBack = onBack,
        onQueryChange = { newQuery ->
            query = newQuery
            locationViewModel.onSearchQueryChanged(newQuery)
        },
        onOpenMapClick = onOpenMap,
        onSuggestionClick = ::selectSuggestion,
        onConfirmClick = {
            val first = suggestions.firstOrNull()
            when {
                first != null -> selectSuggestion(first)
                query.isNotBlank() -> resolveAndReturn(query.trim())
                else -> onOpenMap()
            }
        }
    )
}
