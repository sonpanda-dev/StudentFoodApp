package com.example.studentfood.feature.owner.manage.link_place.claim

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class PlaceClaimViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases,
    private val storageDataSource: StorageDataSource
) :
    ViewModel() {
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val success = MutableLiveData<Boolean?>(false)
    private val ownerClaims = MutableLiveData<MutableList<PlaceClaim?>?>()
    private val placeDetails = MutableLiveData<Place?>()

    fun fetchPlaceDetails(placeId: String?) {
        if (placeId == null || placeId.trim { it <= ' ' }.isEmpty()) return

        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val place = withContext(Dispatchers.IO) {
                    placeUseCases.getPlaceDetail(placeId).await()
                }
                isLoading.setValue(false)
                placeDetails.setValue(place)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoading.setValue(false)
                errorMessage.setValue("Lỗi khi tải thông tin quán: " + throwable.message)
            }
        }
    }

    fun fetchOwnerClaims(ownerId: String?) {
        if (ownerId == null || ownerId.trim { it <= ' ' }.isEmpty()) return

        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val claims = withContext(Dispatchers.IO) {
                    placeUseCases.getOwnerClaims(ownerId).await()
                }
                isLoading.setValue(false)
                ownerClaims.setValue(claims?.toMutableList())
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoading.setValue(false)
                errorMessage.setValue("Lỗi khi tải danh sách yêu cầu: " + throwable.message)
            }
        }
    }

    /**
     * Gửi yêu cầu nhận chủ quán ăn (Claim).
     * Mọi logic ghi bảng và transaction được chuyển vào UseCase xử lý.
     */
    fun submitClaim(claim: PlaceClaim?, place: Place?, user: User?) {
        if (claim == null || place == null || user == null) {
            errorMessage.value = "Dữ liệu không hợp lệ"
            return
        }

        isLoading.setValue(true)
        errorMessage.setValue(null)

        viewModelScope.launch {
            try {
                val resultSuccess = withContext(Dispatchers.IO) {
                    val preparedClaim = prepareClaimForSubmit(claim)
                    placeUseCases.submitPlaceClaim(preparedClaim, place, user).await()
                }
                isLoading.setValue(false)
                success.setValue(resultSuccess)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                isLoading.setValue(false)
                Log.e(TAG, "Lỗi gửi claim: ", error)
                errorMessage.setValue("Lỗi hệ thống: " + error.message)
            }
        }
    }

    /**
     * Upload các ảnh minh chứng đang là URI cục bộ (content://, file://) lên storage,
     * sau đó thay thế bằng public URL trước khi gửi claim lên backend.
     */
    private suspend fun prepareClaimForSubmit(claim: PlaceClaim): PlaceClaim {
        val images = claim.proofImages ?: return claim
        val localUris = images.filter { isLocalUri(it) }
        if (localUris.isEmpty()) return claim

        val ownerId = claim.ownerId ?: "unknown"
        val batch = System.currentTimeMillis()

        val urls = ArrayList<String>(localUris.size)
        for (index in localUris.indices) {
            val url = storageDataSource.uploadImage(
                "claims/$ownerId/${batch}_$index.jpg",
                Uri.parse(localUris[index])
            ).await()
            urls.add(url)
        }

        var idx = 0
        val resolved = images.map { image ->
            if (isLocalUri(image)) urls[idx++] else image
        }
        claim.proofImages = resolved.toMutableList()
        claim.proofImage = resolved.firstOrNull()
        return claim
    }

    private fun isLocalUri(value: String): Boolean =
        value.startsWith("content://") || value.startsWith("file://")

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun getSuccess(): LiveData<Boolean?> {
        return success
    }

    fun getOwnerClaims(): LiveData<MutableList<PlaceClaim?>?> {
        return ownerClaims
    }

    fun getPlaceDetails(): LiveData<Place?> {
        return placeDetails
    }

    fun clearError() {
        errorMessage.setValue(null)
    }

    fun consumeSuccess() {
        success.setValue(false)
    }

    companion object {
        private const val TAG = "PlaceClaimVM"
    }
}