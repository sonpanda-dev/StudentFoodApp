package com.example.studentfood.feature.home.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.usecase.place.GetAllCategoryGroupsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AllCategoriesViewModel @Inject constructor(
    private val getAllCategoryGroupsUseCase: GetAllCategoryGroupsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AllCategoriesUiState())
    val uiState: StateFlow<AllCategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategoryGroups()
    }

    fun loadCategoryGroups() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val groups = withContext(Dispatchers.IO) {
                    getAllCategoryGroupsUseCase.execute().await()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groups = groups.orEmpty().filterNotNull(),
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Không thể tải danh mục"
                    )
                }
            }
        }
    }
}
