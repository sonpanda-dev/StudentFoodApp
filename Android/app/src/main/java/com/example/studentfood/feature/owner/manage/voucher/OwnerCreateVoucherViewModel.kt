package com.example.studentfood.feature.owner.manage.voucher

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.domain.repository.common.PromotionRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

/**
 * ViewModel quản lý Bảng tin Ưu đãi / Deal tại quán cho chủ quán.
 * Không yêu cầu các trường thương mại điện tử (mã code, đơn tối thiểu, số lượng).
 */
@HiltViewModel
class OwnerCreateVoucherViewModel @Inject constructor(
    private val promotionRepository: PromotionRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val isLoading = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val successMessage = MutableLiveData<String?>()
    private val promotions = MutableLiveData<MutableList<Promotion?>?>()

    fun loadPromotions(placeId: String?) {
        if (placeId.isNullOrBlank()) return

        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    promotionRepository.getRestaurantPromotionsRemote(placeId, false).await()
                }
                promotions.value = list.orEmpty().toMutableList()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                errorMessage.value = "Lỗi tải bảng tin ưu đãi: ${throwable.message.orEmpty()}"
            }
        }
    }

    fun createDeal(
        placeId: String?,
        title: String?,
        dealTag: String?,
        conditionText: String?,
        description: String?,
        expiryDate: Long
    ) {
        if (placeId.isNullOrBlank()) {
            errorMessage.value = "Không xác định được quán ăn"
            return
        }
        val cleanTitle = title?.trim().orEmpty()
        if (cleanTitle.isEmpty()) {
            errorMessage.value = "Vui lòng nhập tiêu đề ưu đãi"
            return
        }
        if (expiryDate > 0L && expiryDate <= System.currentTimeMillis()) {
            errorMessage.value = "Ngày hết hạn phải ở trong tương lai"
            return
        }

        val userId = userRepository.getCurrentUser()?.userId
        val deal = Promotion().apply {
            refId = placeId
            refType = Promotion.PromoRefType.PLACE
            this.title = cleanTitle
            this.dealTag = dealTag?.trim()?.takeIf { it.isNotEmpty() }
            this.conditionText = conditionText?.trim()?.takeIf { it.isNotEmpty() }
            this.description = description?.trim()?.takeIf { it.isNotEmpty() }
            this.discountType = Promotion.DiscountType.INFO
            this.discountValue = 0.0
            this.minOrderValue = 0.0
            this.quantity = 0
            this.createdBy = userId
            this.startDate = System.currentTimeMillis()
            this.endDate = if (expiryDate > 0L) expiryDate else 0L
            this.isActive = true
        }

        isLoading.value = true
        viewModelScope.launch {
            try {
                val created = withContext(Dispatchers.IO) {
                    promotionRepository.createPromotionRemote(placeId, deal).await()
                }
                isLoading.value = false
                if (created != null) {
                    successMessage.value = "Đã đăng ưu đãi lên bảng tin quán!"
                    loadPromotions(placeId)
                } else {
                    errorMessage.value = "Không thể đăng ưu đãi"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoading.value = false
                errorMessage.value = throwable.message ?: "Lỗi khi đăng ưu đãi"
            }
        }
    }

    fun toggleDealStatus(placeId: String?, promoId: String?, nextActive: Boolean) {
        if (promoId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    promotionRepository.updatePromotionStatusRemote(promoId, nextActive).await()
                }
                loadPromotions(placeId)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                errorMessage.value = throwable.message ?: "Không thể cập nhật trạng thái ưu đãi"
            }
        }
    }

    fun deleteDeal(placeId: String?, promoId: String?) {
        if (promoId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    promotionRepository.deletePromotionRemote(promoId).await()
                }
                successMessage.value = "Đã xóa ưu đãi khỏi quán"
                loadPromotions(placeId)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                errorMessage.value = throwable.message ?: "Không thể xóa ưu đãi"
            }
        }
    }

    fun getIsLoading(): LiveData<Boolean?> = isLoading
    fun getErrorMessage(): LiveData<String?> = errorMessage
    fun getSuccessMessage(): LiveData<String?> = successMessage
    fun getPromotions(): LiveData<MutableList<Promotion?>?> = promotions

    fun clearMessages() {
        errorMessage.value = null
        successMessage.value = null
    }
}
