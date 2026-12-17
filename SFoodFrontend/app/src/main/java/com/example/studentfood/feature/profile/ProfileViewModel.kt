package com.example.studentfood.feature.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.StudentApiService
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.place.PlaceClaimRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.auth.AuthUseCases
import com.example.studentfood.domain.usecase.user.GetCurrentUserUseCase
import com.example.studentfood.domain.usecase.user.UpdatePersonalInfoUseCase
import com.example.studentfood.feature.profile.points.StudentPointsSummaryUi
import com.example.studentfood.feature.profile.points.parseStudentPointsSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val placeClaimRepository: PlaceClaimRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updatePersonalInfoUseCase: UpdatePersonalInfoUseCase,
    private val authUseCases: AuthUseCases,
    private val studentApiService: StudentApiService
) : ViewModel() {

    private var userObserverJob: Job? = null
    private var claimObserverJob: Job? = null
    private var observedClaimUserId: String? = null

    private val userProfile = MutableLiveData<User?>()
    private val latestClaim = MutableLiveData<PlaceClaim?>()
    private val pointsSummary = MutableLiveData<StudentPointsSummaryUi?>()
    private val pointsLoading = MutableLiveData<Boolean>(false)
    private val equippingTitleId = MutableLiveData<String?>()
    private val logoutSuccess = MutableLiveData<Boolean?>(false)
    private val toastMessage = MutableLiveData<String?>()
    private val error = MutableLiveData<String?>()
    private val loading = MutableLiveData<Boolean?>(false)

    fun getUserProfile(): LiveData<User?> = userProfile
    fun getLatestClaim(): LiveData<PlaceClaim?> = latestClaim
    fun getPointsSummary(): LiveData<StudentPointsSummaryUi?> = pointsSummary
    fun getPointsLoading(): LiveData<Boolean> = pointsLoading
    fun getEquippingTitleId(): LiveData<String?> = equippingTitleId
    fun getLogoutSuccess(): LiveData<Boolean?> = logoutSuccess
    fun getToastMessage(): LiveData<String?> = toastMessage
    fun getError(): LiveData<String?> = error
    fun getLoading(): LiveData<Boolean?> = loading

    init {
        val currentId = userRepository.getCurrentUserId()
        if (!currentId.isNullOrBlank()) {
            userProfile.value = userRepository.getCurrentUser()
            loading.value = true
        }
    }

    fun hasLoggedInSession(): Boolean = !userRepository.getCurrentUserId().isNullOrBlank()

    fun loadUserProfile() {
        val userId = userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            userProfile.value = null
            pointsSummary.value = null
            loading.value = false
            return
        }

        loading.value = true
        val cached = userRepository.getCurrentUser()
        if (cached != null) {
            userProfile.value = cached
        }

        if (userObserverJob?.isActive != true) {
            userObserverJob = viewModelScope.launch {
                try {
                    userRepository.observeUser(userId)
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { user ->
                            if (user != null) {
                                userProfile.value = user
                                observeLatestClaim(user.userId)
                            }
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    loading.value = false
                    error.value = "Lỗi tải thông tin: ${throwable.message.orEmpty()}"
                }
            }
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    getCurrentUserUseCase.execute(GetCurrentUserUseCase.Params.refresh()).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            } finally {
                loading.value = false
            }
        }

        loadPointsSummary(userId)
    }

    fun loadPointsSummary(explicitUserId: String? = null) {
        val userId = explicitUserId ?: userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            pointsSummary.value = null
            pointsLoading.value = false
            return
        }
        pointsLoading.value = true
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    studentApiService.getPointsSummary(userId).await()
                }
                pointsLoading.value = false
                if (res != null && res.isSuccess && res.data != null) {
                    pointsSummary.value = parseStudentPointsSummary(res.data)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                pointsLoading.value = false
            }
        }
    }

    fun equipTitle(titleId: String) {
        val userId = userRepository.getCurrentUserId() ?: return
        if (equippingTitleId.value != null) return
        equippingTitleId.value = titleId
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    studentApiService.equipTitle(userId, mapOf("titleId" to titleId)).await()
                }
                equippingTitleId.value = null
                if (res != null && res.isSuccess && res.data != null) {
                    pointsSummary.value = parseStudentPointsSummary(res.data)
                    toastMessage.value = res.message ?: "Đã đổi danh hiệu thành công!"
                } else {
                    error.value = res?.message ?: "Không thể đổi danh hiệu"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                equippingTitleId.value = null
                error.value = throwable.message ?: "Không thể đổi danh hiệu"
            }
        }
    }

    private fun observeLatestClaim(userId: String?) {
        if (userId.isNullOrBlank()) return
        if (observedClaimUserId == userId && claimObserverJob?.isActive == true) {
            return
        }
        claimObserverJob?.cancel()
        observedClaimUserId = userId
        claimObserverJob = viewModelScope.launch {
            try {
                placeClaimRepository.observeLatestClaimByOwner(userId)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { value ->
                        latestClaim.value = value
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun updatePersonalInfo(
        fullName: String?,
        email: String?,
        gender: String?,
        birthDate: Long,
        university: String?
    ) {
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            error.value = "Bạn cần đăng nhập để cập nhật thông tin"
            return
        }

        loading.value = true
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    updatePersonalInfoUseCase.execute(userId, fullName, email, gender, birthDate, university).await()
                }
                loading.value = false
                if (result != null && result.isSuccess()) {
                    userProfile.value = result.getUser()
                    toastMessage.value = result.getMessage()
                } else {
                    error.value = result?.getMessage() ?: "Không thể cập nhật thông tin"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                loading.value = false
                error.value = "Lỗi hệ thống: ${throwable.message.orEmpty()}"
            }
        }
    }

    var isBiometricEnabled: Boolean
        get() {
            val userId = userRepository.getCurrentUserId()
            return userId != null && userRepository.isBiometricEnabled(userId)
        }
        set(enabled) {
            val userId = userRepository.getCurrentUserId()
            if (userId != null) {
                userRepository.setBiometricEnabled(userId, enabled)
            }
        }

    fun logout() {
        loading.value = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.logout().await()
                }
                loading.value = false
                logoutSuccess.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                loading.value = false
                error.value = "Đăng xuất thất bại: ${throwable.message.orEmpty()}"
            }
        }
    }

    fun clearMessages() {
        toastMessage.value = null
        error.value = null
    }

    fun consumeLogoutSuccess() {
        logoutSuccess.value = false
    }
}
