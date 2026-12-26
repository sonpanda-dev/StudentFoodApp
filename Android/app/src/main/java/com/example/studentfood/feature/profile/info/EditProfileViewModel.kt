package com.example.studentfood.feature.profile.info

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.user.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val userRepository: UserRepository,
    private val storageDataSource: StorageDataSource
) : ViewModel() {

    private val updateResult = MutableLiveData<UpdateProfileUseCase.Result?>()
    private val loading = MutableLiveData<Boolean?>(false)
    private val currentUser = MutableLiveData<User?>()

    fun getUpdateResult(): LiveData<UpdateProfileUseCase.Result?> = updateResult
    fun getLoading(): LiveData<Boolean?> = loading
    fun getCurrentUser(): LiveData<User?> = currentUser

    fun loadUser(user: User?) {
        val resolved = user ?: userRepository.getCurrentUser()
        if (resolved != null) {
            currentUser.value = resolved
        }
    }

    fun consumeUpdateResult() {
        updateResult.value = null
    }

    fun updateProfile(
        fullName: String?,
        username: String?,
        avatarUri: String?,
        bio: String?,
        gender: String?,
        birthDate: Long,
        university: String?,
        businessLicense: String?
    ) {
        val user = currentUser.value
        val uid = user?.userId
        if (user == null || uid == null) {
            updateResult.value = UpdateProfileUseCase.Result.error("Bạn cần đăng nhập để cập nhật hồ sơ")
            return
        }

        loading.value = true

        val targetUsername = username?.trim().orEmpty()
        val usernameChanged = targetUsername.isNotEmpty() &&
            !targetUsername.equals(user.username, ignoreCase = true)

        if (usernameChanged) {
            if (targetUsername.length < 3 || targetUsername.length > 30) {
                loading.value = false
                updateResult.value =
                    UpdateProfileUseCase.Result.error("Tên tài khoản phải từ 3 đến 30 ký tự")
                return
            }
            if (!targetUsername.matches("^[a-zA-Z0-9_.]+$".toRegex())) {
                loading.value = false
                updateResult.value = UpdateProfileUseCase.Result.error(
                    "Tên tài khoản chỉ được chứa chữ cái, số, dấu chấm hoặc gạch dưới"
                )
                return
            }
        }

        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (usernameChanged) {
                        val isTaken = userRepository.isUsernameTaken(targetUsername, uid).await()
                        require(!isTaken) { "Tên tài khoản @$targetUsername đã có người sử dụng" }
                    }
                    val finalAvatarUrl = if (avatarUri != null &&
                        (avatarUri.startsWith("content://") || avatarUri.startsWith("file://"))
                    ) {
                        val storagePath = "avatars/${uid}_${System.currentTimeMillis()}.jpg"
                        storageDataSource.uploadImage(storagePath, Uri.parse(avatarUri)).await()
                    } else {
                        avatarUri.orEmpty()
                    }
                    if (usernameChanged) {
                        userRepository.registerUsername(targetUsername, uid).await()
                    }
                    val finalUsername = targetUsername.ifEmpty { user.username }
                    updateProfileUseCase.execute(
                        uid,
                        fullName,
                        finalUsername,
                        finalAvatarUrl,
                        bio,
                        gender,
                        birthDate,
                        university,
                        businessLicense
                    ).await()
                }
                loading.value = false
                updateResult.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                loading.value = false
                updateResult.value = UpdateProfileUseCase.Result.error(
                    throwable.message ?: "Không thể cập nhật hồ sơ"
                )
            }
        }
    }
}
