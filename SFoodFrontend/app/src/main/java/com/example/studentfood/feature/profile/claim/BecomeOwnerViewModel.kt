package com.example.studentfood.feature.profile.claim

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.repository.place.PlaceClaimRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class BecomeOwnerViewModel @Inject constructor(
    private val storageDataSource: StorageDataSource,
    private val placeClaimRepository: PlaceClaimRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val isLoading = MutableLiveData<Boolean?>(false)
    private val successMessage = MutableLiveData<String?>()
    private val errorMessage = MutableLiveData<String?>()

    fun submitBecomeOwnerRequest(businessLicense: String?, imageUris: List<Uri>) {
        val userId = userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            errorMessage.value = "Lỗi: Không tìm thấy thông tin người dùng"
            return
        }
        if (imageUris.isEmpty()) {
            errorMessage.value = "Vui lòng tải lên ảnh giấy phép"
            return
        }

        isLoading.value = true
        val now = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val downloadUrls = ArrayList<String>(imageUris.size)
                    for (uri in imageUris) {
                        val path = "licenses/${userId}_${System.currentTimeMillis()}_${uri.lastPathSegment}.jpg"
                        downloadUrls.add(storageDataSource.uploadImage(path, uri).await())
                    }
                    val claim = PlaceClaim().apply {
                        ownerId = userId
                        proofImage = downloadUrls.firstOrNull()
                        proofImages = downloadUrls.toMutableList()
                        note = "Yêu cầu nâng cấp lên Chủ quán. Giấy phép: ${businessLicense.orEmpty()}"
                        status = "PENDING"
                        placeId = "UPGRADE_REQUEST"
                        placeName = "Yêu cầu nâng cấp tài khoản"
                        createdAt = now
                    }
                    placeClaimRepository.submitClaim(claim).await()
                }
                isLoading.value = false
                successMessage.value = "Yêu cầu của bạn đã được gửi và đang chờ duyệt!"
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoading.value = false
                errorMessage.value =
                    "Lỗi: ${throwable.localizedMessage ?: throwable.message ?: "Không thể gửi yêu cầu"}"
            }
        }
    }

    fun getIsLoading(): LiveData<Boolean?> = isLoading
    fun getSuccessMessage(): LiveData<String?> = successMessage
    fun getErrorMessage(): LiveData<String?> = errorMessage

    fun clearMessages() {
        successMessage.value = null
        errorMessage.value = null
    }
}
