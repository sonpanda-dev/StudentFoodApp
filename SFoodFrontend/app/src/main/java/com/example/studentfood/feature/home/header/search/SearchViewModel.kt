package com.example.studentfood.feature.home.header.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.SearchHistory
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.common.SearchHistoryRepository
import com.example.studentfood.domain.repository.common.TrendingRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: SearchHistoryRepository,
    private val categoryRepository: CategoryRepository,
    private val trendingRepository: TrendingRepository,
    private val userRepository: UserRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var liveSearchJob: Job? = null
    private var guestHistoryIdCounter = -1

    init {
        loadHistory()
        loadCategories()
        loadFeaturedDishes()
    }

    private val currentUserId: String?
        get() {
            userRepository.getCurrentUser()?.userId?.takeIf { it.isNotBlank() }?.let { return it }
            return userRepository.getCurrentUserId()?.takeIf { it.isNotBlank() }
        }

    fun updateLocation(lat: Double, lng: Double) {
        if (lat == 0.0 && lng == 0.0) return
        _uiState.update { state ->
            if (state.userLat == lat && state.userLng == lng) state
            else state.copy(userLat = lat, userLng = lng)
        }
    }

    fun onQueryChanged(newQuery: String) {
        val trimmed = newQuery.trim()
        val currentState = _uiState.value

        if (trimmed.isEmpty()) {
            liveSearchJob?.cancel()
            _uiState.update {
                it.copy(
                    query = newQuery,
                    matchedHistory = emptyList(),
                    matchedCategories = emptyList(),
                    suggestedPlaces = emptyList(),
                    isSearchingPlaces = false,
                    hasSearchedLive = false
                )
            }
            return
        }

        val normalizedQuery = normalizeText(trimmed)
        val matchedHist = currentState.history
            .mapNotNull { it.queryText?.trim()?.takeIf(String::isNotEmpty) }
            .distinctBy { it.lowercase(Locale.getDefault()) }
            .filter { normalizeText(it).contains(normalizedQuery) }
            .take(5)

        val matchedCats = currentState.categories
            .filter { cat ->
                val name = cat.categoryName.orEmpty()
                name.isNotBlank() && normalizeText(name).contains(normalizedQuery)
            }
            .take(6)

        _uiState.update {
            it.copy(
                query = newQuery,
                matchedHistory = matchedHist,
                matchedCategories = matchedCats,
                isSearchingPlaces = true
            )
        }

        scheduleLivePlaceSearch(trimmed)
    }

    private fun scheduleLivePlaceSearch(keyword: String) {
        liveSearchJob?.cancel()
        liveSearchJob = viewModelScope.launch {
            delay(LIVE_SEARCH_DEBOUNCE_MS)
            executeLivePlaceSearch(keyword)
        }
    }

    private suspend fun executeLivePlaceSearch(keyword: String) {
        val normalizedKeyword = normalizeText(keyword)
        try {
            val results = withContext(Dispatchers.IO) {
                val directMatches = try {
                    placeRepository.search(keyword, LIVE_SEARCH_LIMIT, 0).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
                val cleanDirect = directMatches.orEmpty().filterNotNull()
                if (cleanDirect.isNotEmpty()) {
                    cleanDirect
                } else {
                    // Fallback lọc không dấu trên danh sách quán đang hoạt động (hỗ trợ gõ không dấu tiếng Việt)
                    try {
                        placeRepository.getActiveApproved(40, 0).await()
                            .orEmpty()
                            .filterNotNull()
                            .filter { matchesPlaceNormalized(it, normalizedKeyword) }
                            .take(LIVE_SEARCH_LIMIT)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }
            // Bỏ qua nếu người dùng đã đổi từ khóa khác
            if (_uiState.value.query.trim() != keyword) return
            _uiState.update {
                it.copy(
                    suggestedPlaces = results,
                    isSearchingPlaces = false,
                    hasSearchedLive = true
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi live search: ${e.message}")
            if (_uiState.value.query.trim() != keyword) return
            _uiState.update {
                it.copy(
                    suggestedPlaces = emptyList(),
                    isSearchingPlaces = false,
                    hasSearchedLive = true
                )
            }
        }
    }

    fun loadHistory() {
        val userId = currentUserId
        if (userId == null) {
            return
        }

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    repository.getRecentSearches(userId, 20).await()
                }
                val deduped = deduplicateHistory(data.orEmpty().filterNotNull())
                _uiState.update { it.copy(history = deduped) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi load history: ${e.message}")
                _uiState.update { it.copy(history = emptyList()) }
            }
        }
    }

    fun loadCategories() {
        _uiState.update { it.copy(isCategoriesLoading = true) }
        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    categoryRepository.getActive().await()
                }
                val cats = data.orEmpty().filterNotNull()
                _uiState.update { state ->
                    val normalizedQuery = normalizeText(state.query.trim())
                    val matchedCats = if (normalizedQuery.isEmpty()) {
                        emptyList()
                    } else {
                        cats.filter {
                            normalizeText(it.categoryName.orEmpty()).contains(normalizedQuery)
                        }.take(6)
                    }
                    state.copy(
                        categories = cats,
                        isCategoriesLoading = false,
                        matchedCategories = matchedCats
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi load categories: ${e.message}")
                _uiState.update { it.copy(isCategoriesLoading = false) }
            }
        }
    }

    fun loadFeaturedDishes() {
        _uiState.update { it.copy(isFeaturedDishesLoading = true) }
        viewModelScope.launch {
            try {
                val universityId = userRepository.getCurrentUser()?.getUniversityId()
                val dishes = withContext(Dispatchers.IO) {
                    val scoped = trendingRepository.getTrendingDishes(universityId, 10)
                    if (scoped.isNotEmpty() || universityId.isNullOrBlank()) {
                        scoped
                    } else {
                        trendingRepository.getTrendingDishes(null, 10)
                    }
                }
                _uiState.update {
                    it.copy(
                        featuredDishes = dishes,
                        isFeaturedDishesLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi load featured dishes: ${e.message}")
                _uiState.update { it.copy(isFeaturedDishesLoading = false) }
            }
        }
    }

    fun saveSearch(query: String?) {
        val trimmed = query?.trim().orEmpty()
        if (trimmed.isEmpty()) return

        val userId = currentUserId
        if (userId == null) {
            // Lưu tạm trong phiên cho chế độ khách
            val localEntry = SearchHistory()
                .setSearchId((guestHistoryIdCounter--).toString())
                .setQueryText(trimmed)
                .setTimestamp(System.currentTimeMillis())
            _uiState.update { state ->
                val updated = deduplicateHistory(listOf(localEntry) + state.history)
                state.copy(history = updated)
            }
            return
        }

        val history = SearchHistory()
            .setUserId(userId)
            .setQueryText(trimmed)
            .setTimestamp(System.currentTimeMillis())

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.saveSearchHistory(history).await()
                }
                loadHistory()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi save search: ${e.message}")
            }
        }
    }

    fun deleteHistory(historyId: Int) {
        if (historyId < 0 || currentUserId == null) {
            _uiState.update { state ->
                state.copy(history = state.history.filterNot { it.searchId?.toIntOrNull() == historyId })
            }
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteHistoryById(historyId).await()
                }
                loadHistory()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi delete history: ${e.message}")
            }
        }
    }

    fun clearAllHistory() {
        val userId = currentUserId
        if (userId == null) {
            _uiState.update { it.copy(history = emptyList(), matchedHistory = emptyList()) }
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.clearAllHistory(userId).await()
                }
                _uiState.update { it.copy(history = emptyList(), matchedHistory = emptyList()) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi clear history: ${e.message}")
            }
        }
    }

    private fun deduplicateHistory(items: List<SearchHistory>): List<SearchHistory> {
        val seen = LinkedHashSet<String>()
        val result = ArrayList<SearchHistory>(items.size)
        for (item in items) {
            val key = item.queryText?.trim()?.lowercase(Locale.getDefault()).orEmpty()
            if (key.isNotEmpty() && seen.add(key)) {
                result.add(item)
            }
        }
        return result
    }

    private fun matchesPlaceNormalized(place: Place, normalizedKeyword: String): Boolean {
        if (normalizedKeyword.isEmpty()) return true
        return normalizeText(place.name.orEmpty()).contains(normalizedKeyword)
            || normalizeText(place.address.orEmpty()).contains(normalizedKeyword)
            || normalizeText(place.cuisine.orEmpty()).contains(normalizedKeyword)
            || normalizeText(place.description.orEmpty()).contains(normalizedKeyword)
    }

    private fun normalizeText(input: String): String {
        if (input.isBlank()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(decomposed, "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .lowercase(Locale.getDefault())
            .trim()
    }

    override fun onCleared() {
        liveSearchJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val TAG = "SearchViewModel"
        private const val LIVE_SEARCH_DEBOUNCE_MS = 280L
        private const val LIVE_SEARCH_LIMIT = 12
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }
}
