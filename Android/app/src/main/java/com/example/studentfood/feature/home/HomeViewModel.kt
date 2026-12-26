package com.example.studentfood.feature.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.R
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.domain.model.common.TrendingDish
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.domain.repository.common.BannerRepository
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.common.PromotionRepository
import com.example.studentfood.domain.repository.common.TrendingRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.common.GetLeaderboardUseCase
import com.example.studentfood.feature.home.banner.BannerItem
import com.example.studentfood.feature.home.leaderboard.LeaderboardUiModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * State nội bộ do [HomeViewModel] quản lý (banners, categories, deals, trending, leaderboard, notification badge).
 */
data class HomeDataState(
    val banners: List<BannerItem> = emptyList(),
    val isBannersLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val isCategoriesLoading: Boolean = true,
    val studentDeals: List<StudentDealUiModel> = emptyList(),
    val isDealsLoading: Boolean = false,
    val trendingPlaces: List<TrendingPlaceUiModel> = emptyList(),
    val trendingDishes: List<TrendingDishUiModel> = emptyList(),
    val isTrendingLoading: Boolean = false,
    val leaderboard: LeaderboardUiModel? = null,
    val isLeaderboardLoading: Boolean = true,
    val restaurants: List<Place> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val userName: String? = null,
    val universityId: String? = null,
    val universityName: String? = null,
    val selectedBudgetMaxPrice: Int? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val categoryRepository: CategoryRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository,
    private val getLeaderboardUseCase: GetLeaderboardUseCase,
    private val reviewRepository: ReviewRepository,
    private val bannerRepository: BannerRepository,
    private val promotionRepository: PromotionRepository,
    private val trendingRepository: TrendingRepository
) : ViewModel() {

    private val _dataState = MutableStateFlow(HomeDataState())
    val dataState: StateFlow<HomeDataState> = _dataState.asStateFlow()

    private var unreadBadgeJob: Job? = null

    private var lastLat = 0.0
    private var lastLng = 0.0
    private var lastRestaurantUpdateTime = 0L

    init {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { reviewRepository.syncAllReviews().await() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        loadCurrentUserProfile()
        loadBanners()
        loadCategories()
        loadStudentDeals()
        loadCampusTrending()
        loadLeaderboardData()
        observeInteractionSync()
    }

    /**
     * Tải hồ sơ người dùng hiện tại để cá nhân hóa lời chào và tên trường đại học.
     * Không bịa dữ liệu: nếu user chưa đăng nhập hoặc chưa chọn trường thì để null.
     */
    fun loadCurrentUserProfile() {
        val user = resolveCurrentUser()
        if (user == null) {
            _dataState.update { it.copy(userName = null, universityId = null, universityName = null) }
            return
        }
        val displayName = user.fullName?.takeIf { it.isNotBlank() }
            ?: user.username?.takeIf { it.isNotBlank() }
        val uniId = user.getUniversityId()?.takeIf { it.isNotBlank() }
        val uniName = user.universityShortName?.takeIf { it.isNotBlank() }
            ?: user.universityName?.takeIf { it.isNotBlank() }
        val prevUniId = _dataState.value.universityId
        _dataState.update {
            it.copy(userName = displayName, universityId = uniId, universityName = uniName)
        }
        if (prevUniId != uniId && uniId != null) {
            loadStudentDeals(uniId)
            loadCampusTrending(uniId)
        }
    }

    private fun resolveCurrentUser() = userRepository.getCurrentUser()

    /**
     * Chọn ngân sách ăn uống tối đa (VNĐ). Truyền null để bỏ lọc.
     */
    fun selectBudget(maxPriceVnd: Int?) {
        _dataState.update { state ->
            if (state.selectedBudgetMaxPrice == maxPriceVnd) state
            else state.copy(selectedBudgetMaxPrice = maxPriceVnd)
        }
    }

    private fun observeInteractionSync() {
        viewModelScope.launch {
            InteractionSyncManager.getInstance()
                .observeInteractions()
                .asFlow()
                .catch { /* ignore sync stream errors */ }
                .collect { event ->
                    val model = _dataState.value.leaderboard ?: return@collect
                    var changed = false

                    when (event.targetType) {
                        InteractionSyncManager.TargetType.REVIEW -> {
                            model.reviewList.filterNotNull().firstOrNull { it.id == event.targetId }?.let { r ->
                                when (event.actionType) {
                                    InteractionSyncManager.ActionType.LIKE -> {
                                        r.isLiked = event.state
                                        r.setLikeCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.SAVE -> {
                                        r.isSaved = event.state
                                        r.setSaveCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.SHARE -> {
                                        r.isShared = event.state
                                        r.setShareCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.COMMENT -> {
                                        r.setCommentCount(event.newCount)
                                    }
                                    else -> Unit
                                }
                                changed = true
                            }
                        }

                        InteractionSyncManager.TargetType.POST -> {
                            model.postList.filterNotNull().firstOrNull { it.id == event.targetId }?.let { p ->
                                when (event.actionType) {
                                    InteractionSyncManager.ActionType.LIKE -> {
                                        p.isLiked = event.state
                                        p.setLikeCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.SAVE -> {
                                        p.isSaved = event.state
                                        p.setSaveCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.SHARE -> {
                                        p.isShared = event.state
                                        p.setShareCount(event.newCount)
                                    }
                                    InteractionSyncManager.ActionType.COMMENT -> {
                                        p.setCommentCount(event.newCount)
                                    }
                                    else -> Unit
                                }
                                changed = true
                            }
                        }

                        else -> Unit
                    }

                    if (changed) {
                        val copy = LeaderboardUiModel(
                            model.reviewList.toMutableList(),
                            model.postList.toMutableList(),
                            model.userList.toMutableList(),
                            model.restaurantList.toMutableList(),
                            model.universityList.toMutableList()
                        )
                        _dataState.update { it.copy(leaderboard = copy) }
                    }
                }
        }
    }

    fun loadBanners() {
        _dataState.update { it.copy(isBannersLoading = true) }
        val defaultBanners = listOf(
            BannerItem("1", R.drawable.img_banner1),
            BannerItem("2", R.drawable.img_banner2),
            BannerItem("3", R.drawable.img_banner3),
            BannerItem("4", R.drawable.img_banner4),
            BannerItem("5", R.drawable.img_banner5),
            BannerItem("6", R.drawable.img_banner6),
            BannerItem("7", R.drawable.img_banner7),
            BannerItem("8", R.drawable.img_banner8),
            BannerItem("9", R.drawable.img_banner9)
        )

        viewModelScope.launch {
            try {
                val remoteBanners = bannerRepository.getActiveBanners()
                val mapped = remoteBanners.map { banner ->
                    BannerItem(banner.id, banner.imageUrl, banner.actionTarget).apply {
                        banner.title?.let { title = it }
                        sortOrder = banner.sortOrder
                    }
                }
                _dataState.update {
                    it.copy(banners = mapped, isBannersLoading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.w(TAG, "loadBanners remote fallback to defaults: ${error.message}")
                _dataState.update {
                    it.copy(banners = defaultBanners, isBannersLoading = false)
                }
            }
        }
    }

    fun loadCategories() {
        _dataState.update { it.copy(isCategoriesLoading = true) }
        viewModelScope.launch {
            try {
                val categories = withContext(Dispatchers.IO) { categoryRepository.getActive().await() }
                _dataState.update {
                    it.copy(
                        categories = categories.orEmpty().filterNotNull(),
                        isCategoriesLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading categories", throwable)
                _dataState.update { it.copy(isCategoriesLoading = false) }
            }
        }
    }

    fun loadLeaderboardData() {
        _dataState.update { it.copy(isLeaderboardLoading = true) }
        viewModelScope.launch {
            try {
                val model = withContext(Dispatchers.IO) { getLeaderboardUseCase.getLeaderboard().await() }
                _dataState.update {
                    it.copy(leaderboard = model, isLeaderboardLoading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading leaderboard", throwable)
                _dataState.update { it.copy(isLeaderboardLoading = false) }
            }
        }
    }

    fun loadNotificationBadge(userId: String? = null) {
        val targetUserId = userId?.takeIf { it.isNotBlank() } ?: resolveCurrentUserId()
        if (targetUserId.isNullOrBlank()) {
            _dataState.update { it.copy(unreadNotificationCount = 0) }
            return
        }

        unreadBadgeJob?.cancel()
        unreadBadgeJob = viewModelScope.launch {
            notificationRepository.observeUnreadCount(targetUserId)
                .asFlow()
                .flowOn(Dispatchers.IO)
                .catch { throwable ->
                    Log.e(TAG, "Error observing notification count", throwable)
                    _dataState.update { it.copy(unreadNotificationCount = 0) }
                }
                .collect { count ->
                    _dataState.update { it.copy(unreadNotificationCount = count) }
                }
        }
    }

    fun loadHomeDataWithLocation(lat: Double, lng: Double, force: Boolean = false) {
        if (!force && shouldUseRestaurantCache(lat, lng)) return

        lastLat = lat
        lastLng = lng
        lastRestaurantUpdateTime = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                val places = withContext(Dispatchers.IO) { placeRepository.getAllPlaces(lat, lng).await() }
                _dataState.update {
                    it.copy(restaurants = places.orEmpty().filterNotNull())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading places", throwable)
            }
        }
    }

    fun loadStudentDeals(universityId: String? = _dataState.value.universityId) {
        _dataState.update { it.copy(isDealsLoading = true) }
        viewModelScope.launch {
            try {
                val promos = withContext(Dispatchers.IO) {
                    promotionRepository.getActiveDealsRemote(universityId, 12).await()
                }
                val mapped = promos.orEmpty()
                    .filterNotNull()
                    .filter { it.isActive && !isDealExpired(it.endDate) }
                    .mapNotNull { mapDeal(it) }
                _dataState.update { it.copy(studentDeals = mapped, isDealsLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.w(TAG, "loadStudentDeals error: ${error.message}")
                _dataState.update { it.copy(isDealsLoading = false) }
            }
        }
    }

    fun loadCampusTrending(universityId: String? = _dataState.value.universityId) {
        _dataState.update { it.copy(isTrendingLoading = true) }
        viewModelScope.launch {
            try {
                val remoteDishes = trendingRepository.getTrendingDishes(universityId, 10)
                val dishes = remoteDishes.map { mapTrendingDish(it) }
                _dataState.update { it.copy(trendingDishes = dishes, isTrendingLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.w(TAG, "loadTrendingDishes error: ${error.message}")
                _dataState.update { it.copy(isTrendingLoading = false) }
            }
        }
    }

    private fun isDealExpired(endDateMillis: Long): Boolean {
        return endDateMillis > 0L && endDateMillis < System.currentTimeMillis()
    }

    private fun mapDeal(promo: Promotion): StudentDealUiModel? {
        val id = promo.promoId?.takeIf { it.isNotBlank() } ?: return null
        val placeId = promo.refId?.takeIf { it.isNotBlank() } ?: return null
        val title = promo.title?.takeIf { it.isNotBlank() } ?: "Ưu đãi sinh viên"
        val placeName = promo.placeName?.takeIf { it.isNotBlank() } ?: "Quán quanh trường"
        val badge = promo.resolvedBadge()
        val cond = promo.conditionText?.takeIf { it.isNotBlank() }
            ?: promo.description?.takeIf { it.isNotBlank() }
            ?: if (promo.minOrderValue > 0) {
                val fmt = DecimalFormat("#,###đ")
                "Áp dụng cho hóa đơn từ ${fmt.format(promo.minOrderValue)}"
            } else {
                "Áp dụng trực tiếp tại quán cho sinh viên"
            }
        val expiry = if (promo.endDate > 0L) {
            val out = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            "HSD: ${out.format(Date(promo.endDate))}"
        } else {
            "Đang áp dụng"
        }
        return StudentDealUiModel(
            promoId = id,
            placeId = placeId,
            placeName = placeName,
            title = title,
            description = promo.description?.takeIf { it.isNotBlank() },
            promoCode = promo.promoCode?.takeIf { it.isNotBlank() },
            discountBadge = badge,
            conditionText = cond,
            expiryText = expiry,
            confirmCount = promo.confirmCount
        )
    }

    private fun mapTrendingDish(dish: TrendingDish): TrendingDishUiModel {
        val priceText = if (dish.price > 0) DecimalFormat("#,###đ").format(dish.price) else null
        return TrendingDishUiModel(
            itemId = dish.itemId,
            name = dish.name,
            placeId = dish.placeId,
            placeName = dish.placeName.takeIf { it.isNotBlank() } ?: "Quán quanh trường",
            priceText = priceText,
            imageUrl = dish.imageUrl,
            mentionCount = dish.mentionCount
        )
    }

    fun refreshAll(lat: Double, lng: Double) {
        loadCurrentUserProfile()
        loadBanners()
        loadCategories()
        loadStudentDeals()
        loadCampusTrending()
        loadLeaderboardData()
        loadNotificationBadge()
    }

    private fun resolveCurrentUserId(): String? {
        userRepository.getCurrentUserId()?.takeIf { it.isNotBlank() }?.let { return it }
        userRepository.getCurrentUser()?.userId?.takeIf { it.isNotBlank() }?.let { return it }
        return FirebaseAuth.getInstance().currentUser?.uid?.takeIf { it.isNotBlank() }
    }

    private fun shouldUseRestaurantCache(lat: Double, lng: Double): Boolean {
        if (_dataState.value.restaurants.isEmpty()) return false
        val timeExpired = (System.currentTimeMillis() - lastRestaurantUpdateTime) > RESTAURANT_CACHE_DURATION_MS
        val distanceKm = LocationUtils.calculateDistance(lat, lng, lastLat, lastLng)
        return !timeExpired && distanceKm <= RESTAURANT_MAX_DISTANCE_KM
    }

    companion object {
        private const val TAG = "HomeViewModel"
        private const val RESTAURANT_CACHE_DURATION_MS = 5 * 60 * 1000L
        private const val RESTAURANT_MAX_DISTANCE_KM = 0.3
    }
}
