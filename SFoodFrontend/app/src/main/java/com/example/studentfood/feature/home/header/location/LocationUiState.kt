package com.example.studentfood.feature.home.header.location

data class LocationUiState(
    val query: String = "",
    val suggestions: List<LocationSuggestionItem> = emptyList(),
    val isResolving: Boolean = false
) {
    val sectionTitle: String
        get() = if (query.isNotBlank()) "Địa điểm gợi ý" else "Lịch sử tìm kiếm"
}
