package com.example.studentfood.feature.admin.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.PlaceEditSuggestionApiService
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.domain.model.user.AdminClaimsStats
import com.example.studentfood.domain.repository.admin.AdminDashboardRepository
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val dashboardRepository: AdminDashboardRepository,
    private val adminRemoteDataSource: AdminRemoteDataSource,
    private val userRepository: UserRepository,
    private val placeSuggestionRepository: PlaceSuggestionRepository,
    private val placeContributionRepository: PlaceContributionRepository,
    private val placeEditSuggestionApiService: PlaceEditSuggestionApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData(isRefresh = false)
    }

    fun loadDashboardData(isRefresh: Boolean = false) {
        val currentUser = userRepository.getCurrentUser()
        val displayName = currentUser?.fullName?.takeIf { it.isNotBlank() }
            ?: currentUser?.username?.takeIf { it.isNotBlank() }
            ?: "Quản trị viên"

        _uiState.update {
            it.copy(
                adminName = displayName,
                isLoading = !isRefresh && it.recentActivities.isEmpty() && it.chartData.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }

        val days = _uiState.value.selectedPeriod.days
        loadAdminProfile(currentUser?.userId)
        loadOverviewStats()
        loadContentStats()
        loadRecentActivities()
        loadChartData(days)
        loadPendingCounts()
    }

    fun selectPeriod(period: ChartPeriod) {
        if (_uiState.value.selectedPeriod == period) return
        _uiState.update { it.copy(selectedPeriod = period) }
        loadChartData(period.days)
    }

    private fun loadAdminProfile(userId: String?) {
        if (userId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                val map = withContext(Dispatchers.IO) {
                    adminRemoteDataSource.getAdminProfile(userId).await()
                }
                val staffId = map["staffId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                val level = (map["adminLevel"] as? Number)?.toInt() ?: 1
                val fullName = map["fullName"]?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                _uiState.update { state ->
                    state.copy(
                        adminName = fullName ?: state.adminName,
                        adminStaffId = staffId ?: state.adminStaffId,
                        adminLevel = level
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Admin profile load skipped: ${e.message}")
            }
        }
    }

    private fun loadOverviewStats() {
        viewModelScope.launch {
            try {
                val stats = withContext(Dispatchers.IO) {
                    dashboardRepository.getOverviewStats().await()
                }
                _uiState.update {
                    it.copy(
                        overviewStats = stats,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Overview stats error", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải thống kê tổng quan: ${e.message}"
                    )
                }
            }
        }
    }

    private fun loadContentStats() {
        viewModelScope.launch {
            try {
                val stats = withContext(Dispatchers.IO) {
                    dashboardRepository.getContentStats().await()
                }
                _uiState.update { it.copy(contentStats = stats) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Content stats error: ${e.message}")
            }
        }
    }

    private fun loadRecentActivities() {
        viewModelScope.launch {
            try {
                val activities = withContext(Dispatchers.IO) {
                    dashboardRepository.getRecentActivities(8).await()
                }
                _uiState.update {
                    it.copy(
                        recentActivities = activities.filterNotNull(),
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Recent activities error: ${e.message}")
                _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
            }
        }
    }

    private fun loadChartData(days: Int) {
        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    dashboardRepository.getActivityChartData(days).await()
                }
                _uiState.update { it.copy(chartData = data.filterNotNull()) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Chart data error: ${e.message}")
            }
        }
    }

    fun loadPendingCounts() {
        viewModelScope.launch {
            try {
                val stats = coroutineScope {
                    val sugDeferred = async(Dispatchers.IO) {
                        safeCount { placeSuggestionRepository.countPending().await() }
                    }
                    val editDeferred = async(Dispatchers.IO) {
                        safeCount {
                            val res = placeEditSuggestionApiService.getAdminEditSuggestions("PENDING", 0, 1).await()
                            if (res != null && res.isSuccess && res.data != null) {
                                res.data.totalElements.toInt()
                            } else 0
                        }
                    }
                    val repDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getReports("PENDING", null, 0, 1).await().totalElements.toInt()
                        }
                    }
                    val claimDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getClaims("PENDING", 0, 1).await().totalElements.toInt()
                        }
                    }
                    val contribDeferred = async(Dispatchers.IO) {
                        safeCount { placeContributionRepository.countPending().await() }
                    }

                    AdminClaimsStats(
                        sugDeferred.await(),
                        editDeferred.await(),
                        repDeferred.await(),
                        claimDeferred.await(),
                        contribDeferred.await()
                    )
                }
                _uiState.update { it.copy(pendingStats = stats) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Pending stats error: ${e.message}")
            }
        }
    }

    private suspend fun safeCount(block: suspend () -> Int): Int = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        0
    }

    companion object {
        private const val TAG = "AdminDashboardVM"
    }
}
