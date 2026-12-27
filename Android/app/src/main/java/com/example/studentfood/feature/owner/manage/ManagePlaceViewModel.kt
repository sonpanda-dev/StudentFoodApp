package com.example.studentfood.feature.owner.manage

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.R
import com.example.studentfood.core.common.Resource
import com.example.studentfood.data.remote.datasource.OwnerRemoteDataSource
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.ImageRepository
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.PlaceClaimRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.OwnerRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.place.PlaceUiMapper.getAvatarUrl
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class ManagePlaceViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val reviewRepository: ReviewRepository,
    private val menuItemRepository: MenuItemRepository,
    private val placeClaimRepository: PlaceClaimRepository,
    private val userRepository: UserRepository,
    private val imageRepository: ImageRepository,
    private val ownerRepository: OwnerRepository,
    private val ownerRemoteDataSource: OwnerRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableLiveData<Resource<ManagePlaceState?>?>()
    @JvmField
    var uiState: LiveData<Resource<ManagePlaceState?>?> = _uiState

    private val _toastMessage = MutableLiveData<String?>()
    @JvmField
    var toastMessage: LiveData<String?> = _toastMessage

    fun loadData() {
        _uiState.value = Resource.loading()

        viewModelScope.launch {
            try {
                val state = withContext(Dispatchers.IO) { loadPlaceState() }
                _uiState.value = Resource.success(state)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = Resource.success(ManagePlaceState.noPlace())
            }
        }
    }

    private suspend fun loadPlaceState(): ManagePlaceState {
        val currentUser = userRepository.getCurrentUser()
        if (currentUser == null || currentUser.role != User.Role.OWNER) {
            return ManagePlaceState.noPlace()
        }

        val userId = currentUser.userId

        // 1. Kiểm tra trước xem có yêu cầu xóa quán đang chờ duyệt không
        try {
            val latestClaim = ownerRemoteDataSource.getMyLatestClaim().await()
            val claimStatus = latestClaim["status"]?.toString()
            if ("DELETE_PENDING".equals(claimStatus, ignoreCase = true)) {
                return ManagePlaceState.deletePending()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Không có claim hoặc lỗi mạng -> tiếp tục kiểm tra quán trực tiếp
        }

        // 2. Ưu tiên gọi thẳng GET /api/v1/owner/place (nguồn chuẩn giống Web Owner)
        try {
            val ownerPlaceMap = ownerRemoteDataSource.getOwnerPlace().await()
            val remotePlaceId = ownerPlaceMap["placeId"]?.toString()
            if (isValidId(remotePlaceId)) {
                syncOwner(userId, remotePlaceId!!)
                return buildPlaceState(remotePlaceId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Chưa có quán trên /owner/place -> fallback sang /owner/profile & local
        }

        // 3. Fallback: kiểm tra GET /api/v1/owner/profile
        try {
            val remoteProfile = ownerRemoteDataSource.getOwnerProfile().await()
            val profilePlaceId = remoteProfile["placeId"]?.toString()
            if (isValidId(profilePlaceId)) {
                syncOwner(userId, profilePlaceId!!)
                return buildPlaceState(profilePlaceId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }

        // 4. Fallback cuối: dữ liệu owner local / trạng thái hồ sơ claim
        return try {
            val ownerProfile = userRepository.getOwner(userId).await()
            val placeId = ownerProfile?.getPlaceId()
            if (isValidId(placeId)) {
                buildPlaceState(placeId)
            } else {
                resolveClaimState(userId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            resolveClaimState(userId)
        }
    }

    private suspend fun resolveClaimState(userId: String?): ManagePlaceState {
        return try {
            val claim = placeClaimRepository.getLastClaimByOwner(userId).await()
                ?: return ManagePlaceState.noPlace()
            val status = claim.status

            if ("DELETE_PENDING" == status) {
                return ManagePlaceState.deletePending()
            }

            if ("APPROVED" == status) {
                val claimPlaceId = claim.placeId
                if (!isValidId(claimPlaceId)) {
                    return ManagePlaceState.noPlace()
                }
                syncOwner(userId, claimPlaceId!!)
                return buildPlaceState(claimPlaceId)
            }
            ManagePlaceState.claim(claim)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ManagePlaceState.noPlace()
        }
    }

    private suspend fun buildPlaceState(placeId: String?): ManagePlaceState {
        return try {
            val place = placeRepository.getById(placeId).await()
            coroutineScope {
                val itemsDeferred = async {
                    try {
                        menuItemRepository.getByPlace(placeId).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        mutableListOf<MenuItem>()
                    }
                }
                val countDeferred = async {
                    try {
                        reviewRepository.countReviewsByPlace(placeId).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        0
                    }
                }
                val avgDeferred = async {
                    try {
                        reviewRepository.getAverageRatingByPlace(placeId).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        0f
                    }
                }
                val avatarDeferred = async {
                    resolveAvatar(place)
                }

                val items = itemsDeferred.await()
                val count = countDeferred.await()
                val avg = avgDeferred.await()
                val avatarSource = avatarDeferred.await()
                val menuSummary = formatMenuSummary(items)
                ManagePlaceState.place(place, menuSummary, count, avg, avatarSource)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ManagePlaceState.noPlace()
        }
    }

    private suspend fun syncOwner(userId: String?, placeId: String) {
        try {
            val ownerProfile = ownerRepository.getById(userId).await() ?: return
            var changed = false
            if (!isValidId(ownerProfile.getPlaceId()) || placeId != ownerProfile.getPlaceId()) {
                ownerProfile.setPlaceId(placeId)
                changed = true
            }
            if (!ownerProfile.isVerified) {
                ownerProfile.isVerified = true
                changed = true
            }
            if (changed) {
                ownerRepository.update(ownerProfile).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Ignore sync errors
        }
    }

    private suspend fun resolveAvatar(place: Place?): Any {
        if (place == null) {
            return R.drawable.ic_place
        }

        val avatarUrl = getAvatarUrl(place)
        if (isValidId(avatarUrl)) {
            return avatarUrl!!.trim()
        }

        return try {
            val image = imageRepository.getPrimaryImage(place.placeId, Image.RefType.PLACE).await()
            image.url ?: R.drawable.ic_place
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            try {
                val image = imageRepository.getPrimaryImage(place.placeId, Image.RefType.RESTAURANT).await()
                image.url ?: R.drawable.ic_place
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                R.drawable.ic_place
            }
        }
    }

    fun submitDeleteRequest(restaurant: Place?) {
        if (restaurant == null) return

        val user = userRepository.getCurrentUser()
        if (user == null) {
            _toastMessage.value = "Không thể xác định người dùng"
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.requestDeletePlace("Yêu cầu xóa nhà hàng từ chủ sở hữu").await()
                }
                _toastMessage.value = "Yêu cầu xóa nhà hàng đã được gửi lên hệ thống"
                loadData()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                _toastMessage.value = throwable.message ?: "Không thể gửi yêu cầu xóa"
            }
        }
    }

    fun cancelDeleteRequest() {
        val user = userRepository.getCurrentUser()
        if (user == null) {
            _toastMessage.value = "Không thể xác định người dùng"
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.cancelDeletePlaceRequest().await()
                }
                _toastMessage.value = "Đã hủy yêu cầu xóa thành công"
                loadData()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                _toastMessage.value = throwable.message ?: "Không thể hủy yêu cầu xóa"
            }
        }
    }

    fun cancelClaim() {
        val user = userRepository.getCurrentUser()
        if (user == null) {
            _toastMessage.value = "Không thể xác định người dùng"
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    placeClaimRepository.deleteOldClaimsByOwner(user.userId).await()
                }
                _toastMessage.value = "Đã hủy yêu cầu thành công"
                loadData()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _toastMessage.value = "Không thể hủy yêu cầu"
            }
        }
    }

    fun updatePlaceActive(placeId: String?, active: Boolean) {
        if (!isValidId(placeId)) return
        val nextLiveStatus = if (active) "SELLING_NOW" else "CLOSED_TODAY"
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.updateOwnerPlace(mapOf("liveStatus" to nextLiveStatus)).await()
                    placeRepository.updateActive(placeId, active).await()
                }
                _toastMessage.value = if (active) "Đã mở cửa đón khách!" else "Đã tạm đóng cửa hôm nay!"
                loadData()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                _toastMessage.value = "Lỗi: ${throwable.message.orEmpty()}"
            }
        }
    }

    fun updateLiveStatus(placeId: String?, liveStatus: String) {
        if (!isValidId(placeId)) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.updateOwnerPlace(mapOf("liveStatus" to liveStatus)).await()
                    placeRepository.updateActive(placeId, liveStatus == "SELLING_NOW").await()
                }
                _toastMessage.value = when (liveStatus) {
                    "SELLING_NOW" -> "Đã chuyển trạng thái: Đang mở bán"
                    "SOLD_OUT" -> "Đã chuyển trạng thái: Hết hàng hôm nay"
                    "CLOSED_TODAY" -> "Đã chuyển trạng thái: Hôm nay nghỉ"
                    else -> "Đã cập nhật trạng thái quán"
                }
                loadData()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                _toastMessage.value = "Lỗi cập nhật trạng thái: ${throwable.message.orEmpty()}"
            }
        }
    }

    private fun formatMenuSummary(items: List<MenuItem?>?): String {
        if (items.isNullOrEmpty()) return "0 món"

        var available = 0
        var min = 0.0
        var max = 0.0

        for (item in items) {
            if (item == null) continue
            if (item.isAvailable) available++
            val price = item.price
            if (price > 0 && (min == 0.0 || price < min)) min = price
            if (price > max) max = price
        }

        val nf = NumberFormat.getInstance(Locale("vi", "VN"))
        if (min <= 0 && max <= 0) {
            return "$available/${items.size} món"
        }

        return "$available/${items.size} món · ${nf.format(min)}-${nf.format(max)}đ"
    }

    private fun isValidId(id: String?): Boolean = !id.isNullOrBlank()

    class ManagePlaceState private constructor(
        @JvmField val type: Type?,
        @JvmField val place: Place?,
        @JvmField val menuSummary: String?,
        @JvmField val reviewCount: Int,
        @JvmField val avgRating: Float,
        @JvmField val avatarSource: Any?,
        @JvmField val claim: PlaceClaim?
    ) {
        enum class Type {
            NO_PLACE,
            PLACE,
            CLAIM,
            DELETE_PENDING
        }

        companion object {
            fun noPlace(): ManagePlaceState =
                ManagePlaceState(Type.NO_PLACE, null, null, 0, 0f, null, null)

            fun deletePending(): ManagePlaceState =
                ManagePlaceState(Type.DELETE_PENDING, null, null, 0, 0f, null, null)

            fun claim(claim: PlaceClaim?): ManagePlaceState =
                ManagePlaceState(Type.CLAIM, null, null, 0, 0f, null, claim)

            fun place(
                place: Place?,
                menuSummary: String?,
                reviewCount: Int,
                avgRating: Float,
                avatarSource: Any?
            ): ManagePlaceState = ManagePlaceState(
                Type.PLACE,
                place,
                menuSummary,
                reviewCount,
                avgRating,
                avatarSource,
                null
            )
        }
    }
}
