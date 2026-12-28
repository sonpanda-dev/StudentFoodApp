package com.example.studentfood.feature.place.place_detail.review

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.utils.FileUtils
import com.example.studentfood.data.remote.api.ReportApiService
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

data class StructuredReviewSummaryUi(
    val avgTaste: Float = 0f,
    val avgPortion: Float = 0f,
    val avgHygiene: Float = 0f,
    val avgPrice: Float = 0f,
    val avgService: Float = 0f,
    val avgSpace: Float = 0f,
    val avgSpentAmount: Long = 0L,
    val verifiedCount: Int = 0,
    val withPhotoCount: Int = 0
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context?,
    private val repository: ReviewRepository,
    private val placeRepository: PlaceRepository?,
    private val notificationRepository: NotificationRepository,
    private val storageDataSource: StorageDataSource,
    private val userRepository: UserRepository?,
    private val reportApiService: ReportApiService?
) : ViewModel() {

    private val reviews = MutableLiveData<MutableList<Review?>?>(ArrayList())
    private val starCounts = MutableLiveData<IntArray?>(IntArray(6))
    private val ratingStats = MutableLiveData<FloatArray?>(floatArrayOf(0f, 0f))
    private val structuredSummary = MutableLiveData(StructuredReviewSummaryUi())
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val isSubmitting = MutableLiveData<Boolean?>(false)
    private val isReporting = MutableLiveData(false)
    private val reviewSubmitted = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val reportSuccessMessage = MutableLiveData<String?>()
    private val reportedReviewIds = MutableLiveData<Set<String>>(emptySet())
    private val userExistingReview = MutableLiveData<Review?>(null)

    private var currentTargetId: String? = null
    private var knownTotalReviews = -1

    @JvmField
    var selectedStar: Int = 0

    @JvmField
    var selectedTab: Int = 0

    private var lastReviewSubmitTime = 0L

    @JvmOverloads
    fun loadData(restaurantId: String?, totalReviews: Int = -1) {
        this.currentTargetId = restaurantId
        this.knownTotalReviews = totalReviews
        checkCurrentUserReview(restaurantId)
        startInitialLoad()
    }

    @JvmOverloads
    fun loadPlaceData(placeId: String?, totalReviews: Int = -1) {
        this.currentTargetId = placeId
        this.knownTotalReviews = totalReviews
        checkCurrentUserReview(placeId)
        startInitialLoad()
    }

    private fun startInitialLoad() {
        val targetId = currentTargetId
        if (targetId.isNullOrBlank()) return

        if (knownTotalReviews == 0) {
            applyEmptyReviewState()
            refresh(false)
            return
        }

        if (knownTotalReviews > 0) {
            refresh(true)
            return
        }

        if (placeRepository != null) {
            viewModelScope.launch {
                try {
                    val place = withContext(Dispatchers.IO) {
                        placeRepository.getById(targetId).await()
                    }
                    if (place != null && place.totalReviews == 0) {
                        knownTotalReviews = 0
                        applyEmptyReviewState()
                        refresh(false)
                    } else {
                        if (place != null) {
                            knownTotalReviews = place.totalReviews
                        }
                        refresh(true)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    refresh(true)
                }
            }
        } else {
            refresh(true)
        }
    }

    private fun applyEmptyReviewState() {
        isLoading.value = false
        reviews.value = ArrayList()
        starCounts.value = IntArray(6)
        ratingStats.value = floatArrayOf(0f, 0f)
        structuredSummary.value = StructuredReviewSummaryUi()
    }

    private fun checkCurrentUserReview(targetId: String?) {
        val user = userRepository?.getCurrentUser()
        if (user == null || user.userId == null) {
            userExistingReview.value = null
            return
        }

        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    repository.getUserReviewForTarget(user.userId, targetId).await()
                }
                userExistingReview.value = value
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                userExistingReview.value = null
            }
        }
    }

    fun loadMyReviews(userId: String?) {
        if (userId.isNullOrBlank()) {
            reviews.value = ArrayList()
            return
        }
        isLoading.value = true
        viewModelScope.launch {
            try {
                val userReviews = withContext(Dispatchers.IO) {
                    repository.getByUser(userId).await()
                }
                val safeList = userReviews?.filterNotNull().orEmpty()
                reviews.value = safeList.mapTo(ArrayList()) { it }
                val counts = IntArray(6)
                var sum = 0f
                for (review in safeList) {
                    val stars = max(1, min(5, review.rating.roundToInt()))
                    counts[stars]++
                    sum += review.rating
                }
                starCounts.value = counts
                ratingStats.value = floatArrayOf(
                    if (safeList.isEmpty()) 0f else sum / safeList.size,
                    safeList.size.toFloat()
                )
                isLoading.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage.value = "Không thể tải đánh giá của bạn"
                isLoading.value = false
            }
        }
    }

    fun updateFilter(star: Int, tab: Int) {
        this.selectedStar = star
        this.selectedTab = tab
        if (knownTotalReviews == 0) {
            isLoading.value = false
            reviews.value = ArrayList()
            return
        }
        refresh(true)
    }

    @JvmOverloads
    fun refresh(showShimmer: Boolean = knownTotalReviews != 0) {
        val targetId = currentTargetId
        if (targetId.isNullOrBlank()) return

        isLoading.value = showShimmer
        errorMessage.value = null

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    repository.getReviewData(targetId, selectedStar, selectedTab).await()
                }
                isLoading.value = false
                if (data != null) {
                    val loaded = data.reviews?.filterNotNull().orEmpty()
                    var total = data.totalCount
                    if (total == 0 && loaded.isNotEmpty()) {
                        total = loaded.size
                    }
                    if (selectedStar == 0 && selectedTab == 0) {
                        knownTotalReviews = total
                    }

                    reviews.value = loaded.mapTo(ArrayList()) { it }
                    starCounts.value = data.starCounts ?: IntArray(6)
                    ratingStats.value = floatArrayOf(data.averageRating, total.toFloat())
                    structuredSummary.value = StructuredReviewSummaryUi(
                        avgTaste = data.avgTaste,
                        avgPortion = data.avgPortion,
                        avgHygiene = data.avgHygiene,
                        avgPrice = data.avgPrice,
                        avgService = data.avgService,
                        avgSpace = data.avgSpace,
                        avgSpentAmount = data.avgSpentAmount,
                        verifiedCount = data.verifiedCount,
                        withPhotoCount = data.withPhotoCount
                    )

                    val user = userRepository?.getCurrentUser()
                    if (user?.userId != null) {
                        loaded.firstOrNull { user.userId == it.userId }?.let {
                            userExistingReview.value = it
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoading.value = false
                Log.e(TAG, "Lỗi tải Review: ${throwable.message}")
                if (showShimmer) {
                    errorMessage.value = "Lỗi tải đánh giá: ${throwable.message.orEmpty()}"
                }
            }
        }
    }

    fun canSubmitReview(): Boolean {
        val elapsed = System.currentTimeMillis() - lastReviewSubmitTime
        if (lastReviewSubmitTime > 0 && elapsed < COOLDOWN_MS) {
            val remaining = (COOLDOWN_MS - elapsed) / 1000 + 1
            errorMessage.value = "Bạn thao tác quá nhanh! Vui lòng chờ ${remaining}s nữa nhé."
            return false
        }
        return true
    }

    fun addNewReview(review: Review?) {
        if (review == null || isSubmitting.value == true) return
        if (!canSubmitReview()) return

        val validationErr = ReviewStructuredMeta.validateReviewDraft(
            review.title,
            review.getReviewText().orEmpty(),
            review.spentAmount
        )
        if (validationErr != null) {
            errorMessage.value = validationErr
            return
        }

        isSubmitting.value = true
        reviewSubmitted.value = false

        val media: List<Image?> = review.images?.toList().orEmpty()

        viewModelScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {
                    val uploadedMedia = ArrayList<Image?>(media.size)
                    for (index in media.indices) {
                        uploadedMedia.add(processAndUploadMedia(review, media[index], index))
                    }
                    review.setImages(uploadedMedia)
                    repository.addReview(review).await()
                }
                isSubmitting.value = false
                isLoading.value = false
                if (success == true) {
                    lastReviewSubmitTime = System.currentTimeMillis()
                    userExistingReview.value = review
                    reviewSubmitted.value = true
                    this@ReviewViewModel.selectedStar = 0
                    this@ReviewViewModel.selectedTab = 0
                    this@ReviewViewModel.knownTotalReviews = -1
                    refresh(false)
                    sendReviewNotification(review)
                } else {
                    errorMessage.value = "Không thể gửi đánh giá, vui lòng thử lại"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isSubmitting.value = false
                isLoading.value = false
                Log.e(TAG, "Lỗi gửi Review", throwable)
                errorMessage.value = throwable.message?.takeIf { it.isNotBlank() }
                    ?: "Lỗi gửi đánh giá, vui lòng thử lại"
            }
        }
    }

    fun updateExistingReview(review: Review?) {
        if (review == null || isSubmitting.value == true) return
        if (!canSubmitReview()) return

        val validationErr = ReviewStructuredMeta.validateReviewDraft(
            review.title,
            review.getReviewText().orEmpty(),
            review.spentAmount
        )
        if (validationErr != null) {
            errorMessage.value = validationErr
            return
        }

        isSubmitting.value = true
        reviewSubmitted.value = false

        val media: List<Image?> = review.images?.toList().orEmpty()

        viewModelScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {
                    val uploadedMedia = ArrayList<Image?>(media.size)
                    for (index in media.indices) {
                        uploadedMedia.add(processAndUploadMedia(review, media[index], index))
                    }
                    review.setImages(uploadedMedia)
                    repository.updateReview(review).await()
                }
                isSubmitting.value = false
                isLoading.value = false
                if (success == true) {
                    lastReviewSubmitTime = System.currentTimeMillis()
                    userExistingReview.value = review
                    reviewSubmitted.value = true
                    this@ReviewViewModel.selectedStar = 0
                    this@ReviewViewModel.selectedTab = 0
                    this@ReviewViewModel.knownTotalReviews = -1
                    refresh(false)
                    sendReviewNotification(review)
                } else {
                    errorMessage.value = "Không thể cập nhật đánh giá, vui lòng thử lại"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isSubmitting.value = false
                isLoading.value = false
                Log.e(TAG, "Lỗi cập nhật Review", throwable)
                errorMessage.value = throwable.message?.takeIf { it.isNotBlank() }
                    ?: "Lỗi cập nhật đánh giá, vui lòng thử lại"
            }
        }
    }

    fun toggleHelpful(reviewId: String?) {
        if (reviewId.isNullOrBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.toggleHelpful(reviewId).await()
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.w(TAG, "toggleHelpful failed: ${err.message}")
            }
        }
    }

    fun reportReview(
        reviewId: String,
        reportType: String,
        reportTypeCustom: String,
        description: String
    ) {
        if (reviewId.isBlank() || isReporting.value == true) return
        val service = reportApiService
        if (service == null) {
            errorMessage.value = "Dịch vụ báo cáo tạm thời không khả dụng."
            return
        }
        isReporting.value = true
        viewModelScope.launch {
            try {
                val payload = HashMap<String, Any>().apply {
                    put("targetType", "REVIEW")
                    put("targetId", reviewId)
                    put("reportType", reportType)
                    if (reportTypeCustom.isNotBlank()) put("reportTypeCustom", reportTypeCustom)
                    if (description.isNotBlank()) put("description", description)
                }
                val res = withContext(Dispatchers.IO) {
                    service.createReport(payload).await()
                }
                isReporting.value = false
                if (res != null && res.isSuccess()) {
                    reportedReviewIds.value = reportedReviewIds.value.orEmpty() + reviewId
                    reportSuccessMessage.value =
                        "Đã gửi báo cáo đánh giá tới Ban Quản trị. Cảm ơn bạn đã góp phần giữ cộng đồng minh bạch!"
                } else {
                    errorMessage.value = res?.getMessage()?.takeIf { it.isNotBlank() }
                        ?: "Không thể gửi báo cáo đánh giá."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                isReporting.value = false
                Log.w(TAG, "reportReview failed", err)
                errorMessage.value = err.message?.takeIf { it.isNotBlank() }
                    ?: "Gửi báo cáo thất bại, vui lòng thử lại."
            }
        }
    }

    private fun sendReviewNotification(review: Review) {
        val currentUser = userRepository?.getCurrentUser()
        val userId = currentUser?.userId ?: review.userId
        if (!userId.isNullOrBlank()) {
            val noti = Notification(
                UUID.randomUUID().toString(),
                userId,
                "Đánh giá quán ăn thành công",
                "Cảm ơn bạn đã chia sẻ đánh giá thực tế ${ReviewStructuredMeta.formatScore(review.rating)}/5 cho cộng đồng SFood!",
                Notification.NotificationType.REVIEW
            )
            noti.setRefId(review.targetId)
            noti.setRefType("PLACE")
            noti.setActionType("OPEN_PLACE")
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    notificationRepository.createNotification(noti).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
    }

    private suspend fun processAndUploadMedia(review: Review, image: Image?, index: Int): Image {
        if (image == null) return Image()

        val value = image.getImageValue()
        if (image.source == Image.ImageSource.URL ||
            (value != null && (value.startsWith("http://") || value.startsWith("https://")))
        ) {
            image.sortOrder = index
            image.isPrimary = index == 0
            return image
        }

        val isVideo = image.type == Image.ImageType.VIDEO
        val extension = if (isVideo) ".mp4" else ".jpg"
        val reviewRef = review.getReviewId()?.takeIf { it.isNotEmpty() } ?: "draft"
        val fileName = "rev_${reviewRef}_${index}_${System.currentTimeMillis()}$extension"

        val internalUri = if (context != null && value != null) {
            FileUtils.copyUriToInternalStorage(context, Uri.parse(value), "reviews", fileName)
        } else {
            value?.let { Uri.parse(it) }
        }

        if (internalUri != null) {
            image.setImageValue(internalUri.toString())
            image.source = Image.ImageSource.LOCAL
        }

        val path = "reviews/${review.userId ?: "user"}/$reviewRef/${index}_${System.currentTimeMillis()}$extension"

        if (internalUri == null) {
            image.sortOrder = index
            image.isPrimary = index == 0
            return image
        }

        return try {
            val url = storageDataSource.uploadImage(path, internalUri).await()
            image.setImageValue(url)
            image.source = Image.ImageSource.URL
            image.sortOrder = index
            image.isPrimary = index == 0
            image
        } catch (e: CancellationException) {
            throw e
        } catch (uploadErr: Exception) {
            Log.w(
                TAG,
                "Storage upload failed for media at index $index, fallback to local URI: ${uploadErr.message}"
            )
            image.sortOrder = index
            image.isPrimary = index == 0
            image
        }
    }

    fun addPlaceReview(review: Review) {
        val existing = userExistingReview.value
        if (existing != null && existing.getReviewId() != null) {
            review.setReviewId(existing.getReviewId())
            updateExistingReview(review)
        } else {
            addNewReview(review)
        }
    }

    fun deleteReview(reviewId: String?) {
        if (reviewId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(reviewId).await()
                }
                if (reviewId == userExistingReview.value?.getReviewId()) {
                    userExistingReview.value = null
                }
                knownTotalReviews = -1
                reviewSubmitted.value = true
                refresh(false)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                errorMessage.value = "Lỗi khi xóa đánh giá: ${throwable.message.orEmpty()}"
            }
        }
    }

    fun getReviews(): LiveData<MutableList<Review?>?> = reviews

    fun getStarCounts(): LiveData<IntArray?> = starCounts

    fun getRatingStats(): LiveData<FloatArray?> = ratingStats

    fun getStructuredSummary(): LiveData<StructuredReviewSummaryUi> = structuredSummary

    fun getIsLoading(): LiveData<Boolean?> = isLoading

    fun getIsSubmitting(): LiveData<Boolean?> = isSubmitting

    fun getIsReporting(): LiveData<Boolean> = isReporting

    fun getReviewSubmitted(): LiveData<Boolean?> = reviewSubmitted

    fun getErrorMessage(): LiveData<String?> = errorMessage

    fun getReportSuccessMessage(): LiveData<String?> = reportSuccessMessage

    fun getReportedReviewIds(): LiveData<Set<String>> = reportedReviewIds

    fun getUserExistingReview(): LiveData<Review?> = userExistingReview

    fun consumeReviewSubmitted() {
        reviewSubmitted.value = false
    }

    fun consumeReportSuccessMessage() {
        reportSuccessMessage.value = null
    }

    fun clearErrorMessage() {
        errorMessage.value = null
    }

    companion object {
        private const val TAG = "ReviewViewModel"
        private const val COOLDOWN_MS = 30000L
    }
}
