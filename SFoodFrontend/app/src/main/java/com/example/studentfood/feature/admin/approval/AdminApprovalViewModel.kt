package com.example.studentfood.feature.admin.approval

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.PlaceEditSuggestionApiService
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.domain.model.user.AdminClaimsStats
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository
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
import javax.inject.Inject

@HiltViewModel
class AdminApprovalViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource,
    private val placeSuggestionRepository: PlaceSuggestionRepository,
    private val placeContributionRepository: PlaceContributionRepository,
    private val placeEditSuggestionApiService: PlaceEditSuggestionApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminApprovalUiState())
    val uiState: StateFlow<AdminApprovalUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
    }

    fun loadStatistics() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val (stats, promo, menu) = coroutineScope {
                    val pendingSuggestionsDeferred = async(Dispatchers.IO) {
                        safeCount { placeSuggestionRepository.countPending().await() }
                    }
                    val pendingEditsDeferred = async(Dispatchers.IO) {
                        safeCount {
                            val res = placeEditSuggestionApiService.getAdminEditSuggestions("PENDING", 0, 1).await()
                            if (res != null && res.isSuccess && res.data != null) {
                                res.data.totalElements.toInt()
                            } else 0
                        }
                    }
                    val pendingReportsDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getReports("PENDING", null, 0, 1).await().totalElements.toInt()
                        }
                    }
                    val pendingClaimsDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getClaims("PENDING", 0, 1).await().totalElements.toInt()
                        }
                    }
                    val pendingContributionsDeferred = async(Dispatchers.IO) {
                        safeCount { placeContributionRepository.countPending().await() }
                    }
                    val pendingPromotionsDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getAdminPromotions("PENDING", null, 0, 1).await().totalElements.toInt()
                        }
                    }
                    val pendingMenuContribDeferred = async(Dispatchers.IO) {
                        safeCount {
                            adminRemoteDataSource.getAdminMenuContributions("PENDING", 0, 1).await().totalElements.toInt()
                        }
                    }

                    Triple(
                        AdminClaimsStats(
                            pendingSuggestionsDeferred.await(),
                            pendingEditsDeferred.await(),
                            pendingReportsDeferred.await(),
                            pendingClaimsDeferred.await(),
                            pendingContributionsDeferred.await()
                        ),
                        pendingPromotionsDeferred.await(),
                        pendingMenuContribDeferred.await()
                    )
                }

                _uiState.update {
                    it.copy(
                        stats = stats,
                        pendingPromotions = promo,
                        pendingMenuContributions = menu,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi khi tải dữ liệu thống kê kiểm duyệt", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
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
        private const val TAG = "AdminApprovalVM"
    }
}
