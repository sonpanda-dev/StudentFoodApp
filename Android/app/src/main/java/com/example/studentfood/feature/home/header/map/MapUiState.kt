package com.example.studentfood.feature.home.header.map

import org.maplibre.android.geometry.LatLng

data class MapUiState(
    val address: String = "Đang xác định vị trí...",
    val selectedLatLng: LatLng? = null,
    val isManualPinMode: Boolean = false,
    val isMovingCamera: Boolean = false,
    val isLocating: Boolean = false
)
