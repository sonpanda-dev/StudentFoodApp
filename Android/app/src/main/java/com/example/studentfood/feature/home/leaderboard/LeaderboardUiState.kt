package com.example.studentfood.feature.home.leaderboard

import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.PlaceLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard
import com.example.studentfood.domain.model.user.UniversityLeaderboard
import com.example.studentfood.domain.model.user.UserLeaderboard

data class LeaderboardUiState(
    val isLoading: Boolean = true,
    val reviews: List<ReviewLeaderboard> = emptyList(),
    val posts: List<PostLeaderboard> = emptyList(),
    val users: List<UserLeaderboard> = emptyList(),
    val allPlaces: List<PlaceLeaderboard> = emptyList(),
    val universities: List<UniversityLeaderboard> = emptyList(),
    val selectedUniversityFilter: String = "ALL",
    val errorMessage: String? = null,
    val syncVersion: Int = 0
) {
    val filteredPlaces: List<PlaceLeaderboard>
        get() {
            if (selectedUniversityFilter == "ALL") return allPlaces
            return allPlaces.filter { place ->
                place.universityId.equals(selectedUniversityFilter, ignoreCase = true) ||
                    place.universityNearby.orEmpty().contains(selectedUniversityFilter, ignoreCase = true)
            }
        }
}
