package com.example.studentfood.feature.auth.university

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.user.SelectUniversityUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * ViewModel cho màn hình Chọn trường đại học, dùng StateFlow + Channel.
 */
@HiltViewModel
class SelectUniversityViewModel @Inject constructor(
    private val universityRepository: UniversityRepository,
    private val selectUniversityUseCase: SelectUniversityUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SelectUniversityUiState())
    val uiState: StateFlow<SelectUniversityUiState> = _uiState.asStateFlow()

    private val _events = Channel<SelectUniversityEvent>(Channel.BUFFERED)
    val events: Flow<SelectUniversityEvent> = _events.receiveAsFlow()

    private var currentUser: User? = null
    private var searchJob: Job? = null

    fun setUser(user: User?) {
        currentUser = user
    }

    fun loadUniversities() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val universities = withContext(Dispatchers.IO) {
                    universityRepository.getAllActiveUniversities().await()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        universities = universities.filterNotNull()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = formatErrorMessage(e)
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val universities = withContext(Dispatchers.IO) {
                    if (query.trim().isEmpty()) {
                        universityRepository.getAllActiveUniversities().await()
                    } else {
                        universityRepository.searchUniversities(query).await()
                    }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        universities = universities.filterNotNull()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = formatErrorMessage(e)
                    )
                }
            }
        }
    }

    fun selectUniversity(university: University) {
        _uiState.update { it.copy(selectedUniversity = university) }
    }

    fun confirmSelection() {
        val selected = _uiState.value.selectedUniversity
        if (currentUser == null) {
            currentUser = userRepository.getCurrentUser()
        }
        if (currentUser == null && FirebaseAuth.getInstance().currentUser != null) {
            val fb = FirebaseAuth.getInstance().currentUser
            currentUser = User(fb!!.uid, fb.email, fb.displayName, User.Role.STUDENT, null)
        }

        val user = currentUser
        if (user == null || selected == null) {
            sendEvent(SelectUniversityEvent.ShowError("Vui lòng chọn trường đại học"))
            return
        }

        val uniId = selected.id?.takeIf { it.isNotBlank() } ?: selected.shortName
        _uiState.update { it.copy(isConfirming = true) }

        viewModelScope.launch {
            try {
                val updatedUser = withContext(Dispatchers.IO) {
                    val updated = selectUniversityUseCase
                        .execute(SelectUniversityUseCase.Params.forUser(user, uniId))
                        .await()
                    try {
                        userRepository.updateProfile(updated).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // Best-effort profile sync
                    }
                    updated
                }
                userRepository.saveUserSession(updatedUser)
                _uiState.update { it.copy(isConfirming = false) }
                sendEvent(SelectUniversityEvent.UniversityConfirmed(updatedUser))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isConfirming = false) }
                sendEvent(
                    SelectUniversityEvent.ShowError(
                        e.message ?: "Đã xảy ra lỗi"
                    )
                )
            }
        }
    }

    private fun formatErrorMessage(throwable: Throwable?): String {
        if (throwable == null) {
            return "Không thể tải danh sách trường. Vui lòng thử lại!"
        }
        val msg = throwable.message
        if (msg.isNullOrBlank()) {
            return "Lỗi kết nối mạng. Vui lòng kiểm tra lại đường truyền internet!"
        }
        if (msg.contains("UNAVAILABLE") || msg.contains("network") || msg.contains("IOException") ||
            msg.contains("Socket") || msg.contains("timeout") || msg.contains("failed to connect")
        ) {
            return "Không có kết nối mạng. Vui lòng kiểm tra lại kết nối Wi-Fi/4G và chạm để thử lại!"
        }
        return msg
    }

    private fun sendEvent(event: SelectUniversityEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }

    companion object {
        private const val DEBOUNCE_MS: Long = 300
    }
}
