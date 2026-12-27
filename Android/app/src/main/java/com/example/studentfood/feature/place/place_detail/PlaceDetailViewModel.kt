package com.example.studentfood.feature.place.place_detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.R
import com.example.studentfood.core.common.Constants
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.data.remote.datasource.MenuRemoteDataSource
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.common.Location
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.place.CheckIn
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.LocationRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.common.PromotionRepository
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.CheckInRepository
import com.example.studentfood.domain.repository.place.PlaceDetailRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserEventsRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val placeUseCases: PlaceUseCases,
    private val placeDetailRepository: PlaceDetailRepository,
    private val menuItemRepository: MenuItemRepository,
    private val userEventsRepository: UserEventsRepository,
    private val userRepository: UserRepository,
    private val locationRepository: LocationRepository?,
    private val checkInRepository: CheckInRepository,
    private val notificationRepository: NotificationRepository,
    private val reviewRepository: ReviewRepository?,
    private val placeRepository: PlaceRepository?,
    private val promotionRepository: PromotionRepository,
    private val interactionSyncManager: InteractionSyncManager?,
    private val menuRemoteDataSource: MenuRemoteDataSource,
    private val storageDataSource: StorageDataSource
) : ViewModel() {
    private val placeState = MutableLiveData<Place?>()
    private val distanceDisplay = MutableLiveData<String?>("")
    private val menuGrouped = MutableLiveData<MutableMap<String?, MutableList<MenuItem?>?>?>()
    private val menuItems = MutableLiveData<MutableList<MenuItem?>?>()
    private val menuCategories = MutableLiveData<List<Pair<String, String>>>(emptyList())
    private val ratingStats = MutableLiveData<RatingStats?>()
    private val favorite = MutableLiveData<Boolean?>(false)
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val actionSuccess = MutableLiveData<Boolean?>(false)
    private val error = MutableLiveData<String?>()
    private val checkInCount = MutableLiveData<Int?>(0)
    private val campusTerritory = MutableLiveData<CampusTerritoryUi?>(null)
    private val deals = MutableLiveData<List<Promotion>>(emptyList())
    private val checkInToastEvent = MutableLiveData<String?>()
    private var lastKnownUserLat: Double? = null
    private var lastKnownUserLng: Double? = null

    @Suppress("deprecation")
    fun initFromBundle(bundle: Bundle?) {
        if (bundle == null || placeState.getValue() != null) return
        bundle.setClassLoader(Place::class.java.getClassLoader())

        val dataType = bundle.getString(Constants.DATA_TYPE)
        var placeId = bundle.getString(Constants.EXTRA_PLACE_ID)
        if (placeId == null || placeId.trim { it <= ' ' }.isEmpty()) {
            placeId = bundle.getString("place_id")
        }
        if (placeId == null || placeId.trim { it <= ' ' }.isEmpty()) {
            placeId = bundle.getString("extra_place_id")
        }

        val userLat = bundle.getDouble(Constants.EXTRA_USER_LAT, 0.0)
        val userLng = bundle.getDouble(Constants.EXTRA_USER_LNG, 0.0)
        val precomputedDistance = bundle.getString(Constants.EXTRA_PLACE_DISTANCE)

        // 1. Áp dụng ngay khoảng cách đã tính sẵn nếu có
        if (precomputedDistance != null && !precomputedDistance.trim { it <= ' ' }
                .isEmpty() && (precomputedDistance != "N/A") && (precomputedDistance != "--")) {
            distanceDisplay.setValue(precomputedDistance.trim { it <= ' ' })
        }

        // 2. Thử đọc đối tượng Place được gửi kèm qua Bundle
        var place: Place? = null
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                place = bundle.getParcelable<Place?>(Constants.EXTRA_PLACE, Place::class.java)
            } else {
                place = bundle.getParcelable<Place?>(Constants.EXTRA_PLACE)
            }
        } catch (ignored: Exception) {
        }

        if (place == null) {
            place = PlaceTransferHolder.getPlaceById(placeId)
        }

        if (place != null) {
            place = Place(place)
            ensureDefaultBanners(place)

            // Cập nhật khoảng cách
            if (userLat != 0.0 && userLng != 0.0) {
                updateDistance(place, userLat, userLng)
            } else if (distanceDisplay.getValue() == null || distanceDisplay.getValue()!!
                    .isEmpty() || distanceDisplay.getValue() == "--"
            ) {
                resolveDistanceWithCachedLocation(place)
            }

            // Đồng bộ dữ kiện đánh giá từ item place
            if (place.rating > 0 || place.totalReviews > 0) {
                ratingStats.setValue(RatingStats(place.rating, place.totalReviews))
            }

            placeState.setValue(place)
            loadPlaceData(place.placeId, place.type)
        } else if (placeId != null && !placeId.trim { it <= ' ' }.isEmpty()) {
            fetchPlaceDetail(placeId, userLat, userLng)
        }
    }

    fun initFromIntent(intent: Intent?) {
        if (intent == null) return
        val extras = intent.getExtras()
        if (extras != null) {
            initFromBundle(extras)
        }
    }

    private fun fetchPlaceDetail(placeId: String?, userLat: Double, userLng: Double) {
        if (placeId == null || placeId.trim { it <= ' ' }.isEmpty()) return

        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val place = withContext(Dispatchers.IO) {
                    placeUseCases.getPlaceDetail(placeId).await()
                }
                if (place != null) {
                    ensureDefaultBanners(place)
                    if (userLat != 0.0 && userLng != 0.0) {
                        updateDistance(place, userLat, userLng)
                    } else if (distanceDisplay.value.isNullOrEmpty() || distanceDisplay.value == "--") {
                        resolveDistanceWithCachedLocation(place)
                    }

                    if (place.rating > 0 || place.totalReviews > 0) {
                        ratingStats.value = RatingStats(place.rating, place.totalReviews)
                    }

                    placeState.value = place
                    loadPlaceData(placeId, place.type)
                }
                isLoading.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                var fallback = PlaceTransferHolder.getPlaceById(placeId)
                if (fallback != null) {
                    fallback = Place(fallback)
                    ensureDefaultBanners(fallback)
                    if (userLat != 0.0 && userLng != 0.0) {
                        updateDistance(fallback, userLat, userLng)
                    } else if (distanceDisplay.value.isNullOrEmpty() || distanceDisplay.value == "--") {
                        resolveDistanceWithCachedLocation(fallback)
                    }
                    if (fallback.rating > 0 || fallback.totalReviews > 0) {
                        ratingStats.value = RatingStats(fallback.rating, fallback.totalReviews)
                    }
                    placeState.value = fallback
                    loadPlaceData(placeId, fallback.type)
                } else {
                    error.value = "Lỗi khi tải chi tiết quán: ${e.message.orEmpty()}"
                }
                isLoading.value = false
            }
        }
    }

    /**
     * Tự động lấy vị trí cache của người dùng để tính khoảng cách nếu màn hình trước chưa truyền tọa độ.
     */
    private fun resolveDistanceWithCachedLocation(place: Place?) {
        if (place == null || place.lat == null || place.lon == null || locationRepository == null) return
        viewModelScope.launch {
            try {
                val loc = withContext(Dispatchers.IO) {
                    locationRepository.getCachedLocation().await()
                }
                if (loc != null && loc.latitude != 0.0 && loc.longitude != 0.0) {
                    updateDistance(place, loc.latitude, loc.longitude)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Kiểm tra và tự động bổ sung 6 banner mặc định nếu địa điểm chưa có danh sách ảnh.
     */
    private fun ensureDefaultBanners(place: Place?) {
        if (place == null) return

        val currentImages = place.imageUrls
        if (currentImages == null || currentImages.isEmpty()) {
            val defaultBanners: MutableList<String?> = ArrayList<String?>()
            for (resId in DEFAULT_BANNER_RES_IDS) {
                // Chuyển đổi Resource ID thành URI chuỗi chuẩn để Glide/Adapter có thể đọc được
                val uriString = "android.resource://" + context.getPackageName() + "/" + resId
                defaultBanners.add(uriString)
            }
            place.imageUrls = defaultBanners
        }
    }

    private fun updateDistance(place: Place?, userLat: Double, userLng: Double) {
        if (userLat != 0.0 || userLng != 0.0) {
            lastKnownUserLat = userLat
            lastKnownUserLng = userLng
        }
        if (place != null && place.lat != null && place.lon != null && userLat != 0.0 && userLng != 0.0) {
            val distanceKm = LocationUtils.calculateDistance(userLat, userLng, place.lat, place.lon)
            distanceDisplay.setValue(LocationUtils.formatDistance(distanceKm))
        } else {
            if (distanceDisplay.getValue() == null || distanceDisplay.getValue()!!.isEmpty()) {
                distanceDisplay.setValue("--")
            }
        }
    }

    private fun loadPlaceData(placeId: String?, type: PlaceType?) {
        val safeType = if (type != null) type else PlaceType.UNKNOWN
        loadMenu(placeId, safeType)
        loadRatingStats(placeId)
        loadUserCheckInCount(placeId)
        loadCampusTerritory(placeId)
        loadDeals(placeId)

        val user = userRepository.getCurrentUser()
        if (user != null && user.userId != null) {
            checkFavorite(user.userId, placeId)
            trackView(user.userId, placeId)
        }
    }

    fun loadCampusTerritory(placeId: String?) {
        if (placeId.isNullOrBlank()) return
        val userId = userRepository.getCurrentUser()?.userId
        viewModelScope.launch {
            try {
                val stats = withContext(Dispatchers.IO) {
                    checkInRepository.getCheckInStats(placeId, userId).await()
                }
                campusTerritory.value = parseCampusTerritory(stats)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Giữ nguyên state hiện tại nếu offline
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseCampusTerritory(stats: Map<String, Any>?): CampusTerritoryUi? {
        if (stats == null || stats.isEmpty()) return null
        val domMap = stats["dominantUniversity"] as? Map<String, Any> ?: return null
        val dominantShort = domMap["shortName"]?.toString()?.takeIf { it.isNotBlank() }
            ?: domMap["name"]?.toString()?.takeIf { it.isNotBlank() }
            ?: return null
        val dominantName = domMap["name"]?.toString()?.takeIf { it.isNotBlank() } ?: dominantShort
        val dominantScore = (domMap["activityScore"] as? Number)?.toInt() ?: 0
        val runnerUp = domMap["runnerUpShortName"]?.toString()?.takeIf { it.isNotBlank() }
        val pointsToFlip = (domMap["pointsToFlip"] as? Number)?.toInt() ?: 0

        val rawBreakdown = stats["campusBreakdown"] as? List<*>
        val breakdown = rawBreakdown.orEmpty().mapNotNull { entry ->
            val m = entry as? Map<String, Any> ?: return@mapNotNull null
            val uniId = m["universityId"]?.toString().orEmpty()
            val shortName = m["shortName"]?.toString()?.takeIf { it.isNotBlank() }
                ?: m["name"]?.toString().orEmpty()
            if (shortName.isBlank()) return@mapNotNull null
            CampusTerritoryEntryUi(
                universityId = uniId,
                shortName = shortName,
                name = m["name"]?.toString().orEmpty().ifBlank { shortName },
                activityScore = (m["activityScore"] as? Number)?.toInt() ?: 0,
                checkInCount = (m["checkInCount"] as? Number)?.toInt() ?: 0,
                reviewCount = (m["reviewCount"] as? Number)?.toInt() ?: 0
            )
        }

        return CampusTerritoryUi(
            dominantShortName = dominantShort,
            dominantName = dominantName,
            dominantScore = dominantScore,
            runnerUpShortName = runnerUp,
            pointsToFlip = pointsToFlip,
            breakdown = breakdown
        )
    }

    fun loadMenu(placeId: String?, type: PlaceType?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    placeDetailRepository.getMenuGrouped(placeId, type).await()
                }
                val mapped = LinkedHashMap<String?, MutableList<MenuItem?>?>()
                value?.forEach { (k, v) ->
                    mapped[k] = v?.map { it }?.toMutableList()
                }
                menuGrouped.value = mapped
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Lỗi tải thực đơn"
            }
        }
    }

    fun loadRatingStats(placeId: String?) {
        // 1. Đọc ngay từ Room DB để cập nhật tức thì nếu đã có dữ liệu cache
        viewModelScope.launch {
            try {
                val stats = withContext(Dispatchers.IO) {
                    placeUseCases.getRatingStats(placeId).await()
                }
                val avg = if (stats != null && stats.isNotEmpty()) stats[0] else 0f
                val count = if (stats != null && stats.size > 1) stats[1].toInt() else 0
                if (avg > 0 || count > 0) {
                    ratingStats.value = RatingStats(avg, count)
                    val current = placeState.value
                    if (current != null) {
                        current.rating = avg
                        current.totalReviews = count
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        // 2. Đồng bộ reviews từ Firestore về Room cho quán này
        if (reviewRepository != null && !placeId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    val reviews = withContext(Dispatchers.IO) {
                        reviewRepository.getByTarget(placeId, "PLACE").await()
                    }
                    if (!reviews.isNullOrEmpty()) {
                        var sum = 0f
                        for (r in reviews) {
                            if (r != null) sum += r.rating
                        }
                        val avg = sum / reviews.size
                        val count = reviews.size
                        ratingStats.value = RatingStats(avg, count)
                        val current = placeState.value
                        if (current != null) {
                            current.rating = avg
                            current.totalReviews = count
                        }
                    } else {
                        val current = placeState.value
                        if (current != null && current.totalReviews == 0) {
                            ratingStats.value = RatingStats(0f, 0)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(
                        "PlaceDetailVM",
                        "Lỗi tải review từ Firestore: ${e.message.orEmpty()}"
                    )
                }
            }
        }
    }

    fun checkFavorite(userId: String?, placeId: String?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    placeUseCases.isFavorited(userId, placeId, "PLACE").await()
                }
                favorite.setValue(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun toggleFavorite(userId: String?, placeId: String?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    placeUseCases.toggleFavorite(userId, placeId, "PLACE").await()
                }
                favorite.setValue(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.setValue("Lỗi khi cập nhật yêu thích")
            }
        }
    }

    fun trackView(userId: String?, placeId: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                userEventsRepository.trackAction(userId, placeId, 1).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun loadMenuItems(placeId: String?) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    menuItemRepository.getByPlace(placeId).await()
                }
                menuItems.value = result?.map { it }?.toMutableList()
                loadMenuCategories(placeId)
                isLoading.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Không thể tải danh sách thực đơn"
                isLoading.value = false
            }
        }
    }

    fun loadMenuCategories(placeId: String?) {
        if (placeId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    menuRemoteDataSource.getRestaurantMenu(placeId, true).await()
                }
                val rawCats = data["categories"] as? List<*>
                val parsed = rawCats.orEmpty().mapNotNull { entry ->
                    val map = entry as? Map<*, *> ?: return@mapNotNull null
                    val id = map["categoryId"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val name = map["name"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    id to name
                }
                menuCategories.value = parsed
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep current categories
            }
        }
    }

    fun createMenuCategory(placeId: String?, name: String, onCreated: (String) -> Unit = {}) {
        val trimmed = name.trim()
        if (placeId.isNullOrBlank() || trimmed.isEmpty()) return
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    menuRemoteDataSource.createCategory(placeId, mapOf("name" to trimmed)).await()
                }
                val newId = res["categoryId"]?.toString().orEmpty()
                loadMenuCategories(placeId)
                if (newId.isNotBlank()) onCreated(newId)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.value = err.message ?: "Không thể tạo nhóm món"
            }
        }
    }

    fun getMenuCategories(): LiveData<List<Pair<String, String>>> = menuCategories

    fun saveMenuItem(menuItem: MenuItem?) {
        if (menuItem == null) return
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val rawImg = menuItem.imageUrl?.trim().orEmpty()
                    if (rawImg.startsWith("content://") || rawImg.startsWith("file://")) {
                        val pid = menuItem.placeId ?: "menu"
                        val path = "menu_items/$pid/dish_${UUID.randomUUID()}.jpg"
                        menuItem.imageUrl = storageDataSource.uploadImage(path, Uri.parse(rawImg)).await()
                    }
                    menuItemRepository.insert(menuItem).await()
                }
                isLoading.setValue(false)
                actionSuccess.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.setValue("Không thể lưu món ăn: ${err.message.orEmpty()}")
                isLoading.setValue(false)
            }
        }
    }

    fun updateMenuItem(menuItem: MenuItem?) {
        if (menuItem == null) return
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val rawImg = menuItem.imageUrl?.trim().orEmpty()
                    if (rawImg.startsWith("content://") || rawImg.startsWith("file://")) {
                        val pid = menuItem.placeId ?: "menu"
                        val path = "menu_items/$pid/dish_${UUID.randomUUID()}.jpg"
                        menuItem.imageUrl = storageDataSource.uploadImage(path, Uri.parse(rawImg)).await()
                    }
                    menuItemRepository.update(menuItem).await()
                }
                isLoading.setValue(false)
                actionSuccess.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.setValue("Không thể cập nhật món ăn: ${err.message.orEmpty()}")
                isLoading.setValue(false)
            }
        }
    }

    fun deleteMenuItem(itemId: String?) {
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    menuItemRepository.deleteById(itemId).await()
                }
                isLoading.setValue(false)
                actionSuccess.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.setValue("Không thể xóa món ăn")
                isLoading.setValue(false)
            }
        }
    }

    fun updateAvailability(itemId: String?, available: Boolean) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    menuItemRepository.updateAvailable(itemId, available).await()
                }
                actionSuccess.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.setValue("Không thể cập nhật trạng thái món ăn")
            }
        }
    }

    val directionsUri: Uri?
        /**
         * Mở Google Maps hiển thị ghim & địa chỉ quán để người dùng xem vị trí và bấm Chỉ đường.
         */
        get() {
            val place = placeState.getValue()
            if (place == null) return null
            val lat = place.lat
            val lon = place.lon
            val name = place.name?.trim().orEmpty()
            val address = place.address?.trim().orEmpty()
            val label = listOf(name, address).filter { it.isNotBlank() }.joinToString(", ")
            if (lat != null && lon != null && !(lat == 0.0 && lon == 0.0)) {
                val query = if (label.isNotBlank()) {
                    "$lat,$lon(${Uri.encode(label)})"
                } else {
                    "$lat,$lon"
                }
                return Uri.parse("geo:$lat,$lon?q=$query")
            }
            if (label.isNotBlank()) {
                return Uri.parse("geo:0,0?q=${Uri.encode(label)}")
            }
            return null
        }

    fun loadUserCheckInCount(placeId: String?) {
        if (placeId.isNullOrBlank()) return
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) return
        viewModelScope.launch {
            try {
                val count = withContext(Dispatchers.IO) {
                    checkInRepository.getCheckInCountByUserAndPlaceSync(user.userId, placeId)
                }
                checkInCount.value = count
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private var isCheckingIn = false

    fun performCheckIn(place: Place?) {
        if (isCheckingIn) return
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) {
            error.setValue("Vui lòng đăng nhập để check-in tại quán!")
            return
        }
        if (place == null || place.placeId == null) {
            error.setValue("Thông tin quán không hợp lệ!")
            return
        }
        val placeId: String = place.placeId!!
        val placeName: String = (if (place.name != null) place.name else "Quán ăn")!!

        isCheckingIn = true
        if (com.example.studentfood.BuildConfig.DEBUG) {
            Log.d("CheckInAPI", "Check-in tapped; checking local 2-hour cooldown")
        }
        viewModelScope.launch {
            val ts = try {
                withContext(Dispatchers.IO) {
                    checkInRepository.getLatestCheckInTime(user.userId, placeId) ?: 0L
                }
            } catch (e: CancellationException) {
                isCheckingIn = false
                throw e
            } catch (_: Exception) {
                0L
            }
            if (ts > 0 && (System.currentTimeMillis() - ts < 2 * 60 * 60 * 1000L)) {
                if (com.example.studentfood.BuildConfig.DEBUG) {
                    Log.d("CheckInAPI", "Request skipped: local check-in is still within the 2-hour cooldown")
                }
                isCheckingIn = false
                checkInToastEvent.value =
                    "⚠️ Bạn vừa mới check-in tại quán này rồi! Vui lòng quay lại sau ít nhất 2 tiếng nhé."
            } else {
                executeCheckIn(user, placeId, placeName)
            }
        }
    }

    private suspend fun executeCheckIn(user: User, placeId: String?, placeName: String?) {
        if (com.example.studentfood.BuildConfig.DEBUG) {
            Log.d("CheckInAPI", "Submitting check-in for placeId=$placeId")
        }
        val checkIn = CheckIn()
        checkIn.checkinId = "CHK_" + UUID.randomUUID().toString()
        checkIn.userId = user.userId
        checkIn.placeId = placeId
        checkIn.checkinTime = System.currentTimeMillis()
        checkIn.createdAt = System.currentTimeMillis()
        checkIn.note = "Sinh viên check-in"
        checkIn.latitude = lastKnownUserLat
        checkIn.longitude = lastKnownUserLng

        try {
            withContext(Dispatchers.IO) {
                checkInRepository.insert(checkIn).await()
            }
            val current = placeState.getValue()
            val updatedPlaceCheckInCount =
                (if (current != null) current.checkInCount else 0) + 1
            if (current != null) {
                current.checkInCount = updatedPlaceCheckInCount
                PlaceTransferHolder.setPlace(Place(current))
            }
            if (placeRepository != null) {
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        placeRepository.updateCheckInCount(placeId, updatedPlaceCheckInCount).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                    }
                }
            }
            if (interactionSyncManager != null) {
                interactionSyncManager.emitPlaceCheckIn(placeId, updatedPlaceCheckInCount)
            }

            val noti = Notification(
                "NOTI_CHK_" + System.currentTimeMillis(),
                user.userId,
                "Check-in thành công! 🎉",
                "Bạn vừa check-in tại " + placeName + ". Tích luỹ thêm điểm hoạt động ẩm thực sinh viên!",
                Notification.NotificationType.PLACE,
                placeId,
                false,
                System.currentTimeMillis()
            )
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    notificationRepository.insert(noti).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
            checkInToastEvent.value = "🎉 Check-in thành công tại $placeName (+5 điểm cho trường)!"
            loadUserCheckInCount(placeId)
            loadCampusTerritory(placeId)
        } catch (e: CancellationException) {
            throw e
        } catch (throwable: Exception) {
            if (com.example.studentfood.BuildConfig.DEBUG) {
                Log.e("CheckInAPI", "Check-in request failed", throwable)
            }
            val msg = throwable.message
            if (msg != null && (msg.contains("CHECKIN_TOO_FAR") || msg.contains("quá xa"))) {
                checkInToastEvent.value =
                    "📍 Bạn đang ở quá xa quán (> 1 km). Hãy tới gần quán hơn để check-in tích điểm cho trường nhé!"
            } else if (msg != null && (msg.contains("CHECKIN_TOO_FREQUENT") || msg.contains("2 tiếng"))) {
                checkInToastEvent.value =
                    "⚠️ Bạn vừa mới check-in tại quán này gần đây, vui lòng quay lại sau!"
            } else {
                error.value = "Không thể check-in: ${msg.orEmpty()}"
            }
        } finally {
            isCheckingIn = false
        }
    }

    fun clearCheckInToastEvent() {
        checkInToastEvent.value = null
    }

    fun clearError() {
        error.value = null
    }

    fun getCheckInCount(): LiveData<Int?> {
        return checkInCount
    }

    fun getDeals(): LiveData<List<Promotion>> {
        return deals
    }

    fun loadDeals(placeId: String?) {
        if (placeId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    promotionRepository.getRestaurantPromotionsRemote(placeId, true).await()
                }
                deals.value = list.orEmpty().filterNotNull()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Giữ state hiện tại nếu lỗi mạng
            }
        }
    }

    fun toggleSaveDeal(promoId: String?) {
        if (promoId.isNullOrBlank()) return
        val currentUser = userRepository.getCurrentUser()
        if (currentUser?.userId.isNullOrBlank()) {
            error.value = "Vui lòng đăng nhập để lưu ưu đãi"
            return
        }
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    promotionRepository.toggleSavePromotionRemote(promoId).await()
                }
                val isSaved = result["isSaved"] == true
                val saveCount = (result["saveCount"] as? Number)?.toInt()
                val updated = deals.value.orEmpty().map { item ->
                    if (item.promoId == promoId) {
                        item.copyForStateUpdate().apply {
                            this.isSaved = isSaved
                            if (saveCount != null) this.saveCount = saveCount
                        }
                    } else item
                }
                deals.value = updated
                checkInToastEvent.value = if (isSaved) "Đã lưu ưu đãi vào mục Đã lưu" else "Đã bỏ lưu ưu đãi"
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.value = err.message ?: "Không thể lưu ưu đãi"
            }
        }
    }

    fun voteDeal(promoId: String?, voteType: String) {
        if (promoId.isNullOrBlank()) return
        val currentUser = userRepository.getCurrentUser()
        if (currentUser?.userId.isNullOrBlank()) {
            error.value = "Vui lòng đăng nhập để xác nhận ưu đãi"
            return
        }
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    promotionRepository.votePromotionRemote(promoId, voteType).await()
                }
                val myVote = result["myVote"]?.toString()?.takeIf { it.isNotBlank() }
                val confirmCount = (result["confirmCount"] as? Number)?.toInt()
                val expiredCount = (result["reportExpiredCount"] as? Number)?.toInt()
                val stillActive = result["isActive"] != false

                val updated = deals.value.orEmpty().mapNotNull { item ->
                    if (item.promoId == promoId) {
                        if (!stillActive) null
                        else item.copyForStateUpdate().apply {
                            this.myVote = myVote
                            if (confirmCount != null) this.confirmCount = confirmCount
                            if (expiredCount != null) this.reportExpiredCount = expiredCount
                        }
                    } else item
                }
                deals.value = updated
                checkInToastEvent.value = when (myVote) {
                    "STILL_VALID" -> "Cảm ơn bạn đã xác nhận ưu đãi còn áp dụng!"
                    "EXPIRED" -> "Đã ghi nhận báo hết ưu đãi!"
                    else -> "Đã hủy đánh giá ưu đãi"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.value = err.message ?: "Không thể gửi xác nhận ưu đãi"
            }
        }
    }

    fun contributeDeal(
        placeId: String?,
        title: String,
        dealTag: String?,
        conditionText: String?,
        onDone: () -> Unit
    ) {
        if (placeId.isNullOrBlank()) return
        val currentUser = userRepository.getCurrentUser()
        if (currentUser?.userId.isNullOrBlank()) {
            error.value = "Vui lòng đăng nhập để chia sẻ ưu đãi"
            return
        }
        val deal = Promotion().apply {
            refId = placeId
            refType = Promotion.PromoRefType.PLACE
            this.title = title.trim()
            this.dealTag = dealTag?.trim()?.takeIf { it.isNotEmpty() }
            this.conditionText = conditionText?.trim()?.takeIf { it.isNotEmpty() }
            this.discountType = Promotion.DiscountType.INFO
            this.createdBy = currentUser.userId
            this.startDate = System.currentTimeMillis()
            this.endDate = 0L
            this.isActive = true
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    promotionRepository.createPromotionRemote(placeId, deal).await()
                }
                checkInToastEvent.value = "Cảm ơn bạn đã chia sẻ ưu đãi cho cộng đồng!"
                loadDeals(placeId)
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                error.value = err.message ?: "Không thể đăng ưu đãi"
            }
        }
    }

    fun getCampusTerritory(): LiveData<CampusTerritoryUi?> {
        return campusTerritory
    }

    fun getCheckInToastEvent(): LiveData<String?> {
        return checkInToastEvent
    }

    fun getPlaceState(): LiveData<Place?> {
        return placeState
    }

    fun getDistanceDisplay(): LiveData<String?> {
        return distanceDisplay
    }

    fun getMenuGrouped(): LiveData<MutableMap<String?, MutableList<MenuItem?>?>?> {
        return menuGrouped
    }

    fun getMenuItems(): LiveData<MutableList<MenuItem?>?> {
        return menuItems
    }

    fun getRatingStats(): LiveData<RatingStats?> {
        return ratingStats
    }

    fun getFavorite(): LiveData<Boolean?> {
        return favorite
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getActionSuccess(): LiveData<Boolean?> {
        return actionSuccess
    }

    fun getError(): LiveData<String?> {
        return error
    }

    class RatingStats(@JvmField val average: Float, @JvmField val count: Int)
    companion object {
        // Ảnh đại diện mặc định thống nhất cho toàn bộ quán ăn khi chưa có hình ảnh
        private val DEFAULT_BANNER_RES_IDS = intArrayOf(
            R.drawable.img_place_default
        )
    }
}
