package com.example.studentfood.feature.community.nearby

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.place.PlaceUiMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.function.ToDoubleFunction
import javax.inject.Inject

@HiltViewModel
class UniversityNearbyViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val universityRepository: UniversityRepository,
    private val placeRepository: PlaceRepository,
    private val categoryRepository: CategoryRepository?
) : ViewModel() {

    private val hasUniversityLiveData = MutableLiveData<Boolean?>(false)
    private val currentUserLiveData = MutableLiveData<User?>()
    private val universityLiveData = MutableLiveData<University?>()
    private val allPlacesLiveData = MutableLiveData<MutableList<Place?>?>(ArrayList<Place?>())
    private val filteredPlacesLiveData = MutableLiveData<MutableList<Place?>?>(ArrayList<Place?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()
    private val categoriesLiveData = MutableLiveData<List<Category>>(emptyList())

    private var currentCategoryId: String? = null

    init {
        loadCategories()
        loadUniversityAndPlaces()
        viewModelScope.launch {
            try {
                InteractionSyncManager.getInstance().observeInteractions()
                    .asFlow()
                    .collect { event ->
                        if (event.getTargetType() == InteractionSyncManager.TargetType.PLACE
                            && event.getActionType() == InteractionSyncManager.ActionType.CHECKIN
                        ) {
                            val currentAll = allPlacesLiveData.getValue()
                            val updatedAll = PlaceUiMapper.cloneWithUpdatedCheckIn(
                                currentAll, event.getTargetId(), event.getNewCount()
                            )
                            if (updatedAll !== currentAll) {
                                allPlacesLiveData.setValue(updatedAll)
                                applyFilter(currentCategoryId)
                            }
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun getHasUniversityLiveData(): LiveData<Boolean?> {
        return hasUniversityLiveData
    }

    fun getCurrentUserLiveData(): LiveData<User?> {
        return currentUserLiveData
    }

    fun getUniversityLiveData(): LiveData<University?> {
        return universityLiveData
    }

    fun getFilteredPlacesLiveData(): LiveData<MutableList<Place?>?> {
        return filteredPlacesLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun getErrorMessageLiveData(): LiveData<String?> {
        return errorMessageLiveData
    }

    fun getCategoriesLiveData(): LiveData<List<Category>> {
        return categoriesLiveData
    }

    private fun loadCategories() {
        val repo = categoryRepository ?: return
        viewModelScope.launch {
            try {
                val categories = withContext(Dispatchers.IO) {
                    repo.getActive().await()
                }
                val sorted = categories
                    .filter { it.isActive }
                    .sortedBy { it.sortOrder }
                categoriesLiveData.setValue(sorted)
                applyFilter(currentCategoryId)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.w(TAG, "Lỗi tải danh mục: " + throwable.message)
            }
        }
    }

    fun loadUniversityAndPlaces() {
        isLoadingLiveData.setValue(true)
        val user = userRepository.getCurrentUser()
        currentUserLiveData.setValue(user)

        if (user == null || user.userId == null || user.userId!!.trim { it <= ' ' }.isEmpty()) {
            hasUniversityLiveData.setValue(false)
            isLoadingLiveData.setValue(false)
            return
        }

        val uniId = user.getUniversityId()
        if (uniId != null && !uniId.trim { it <= ' ' }.isEmpty()) {
            fetchUniversity(uniId)
        } else {
            // Thử kéo profile mới nhất
            viewModelScope.launch {
                try {
                    val updatedUser = withContext(Dispatchers.IO) {
                        userRepository.fetchAndCacheUserProfile(user.userId).await()
                    }
                    currentUserLiveData.setValue(updatedUser)
                    if (updatedUser != null && updatedUser.getUniversityId() != null && !updatedUser.getUniversityId()!!
                            .trim { it <= ' ' }.isEmpty()
                    ) {
                        fetchUniversity(updatedUser.getUniversityId())
                    } else {
                        hasUniversityLiveData.setValue(false)
                        isLoadingLiveData.setValue(false)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (err: Exception) {
                    Log.e(TAG, "Lỗi fetch user profile", err)
                    hasUniversityLiveData.setValue(false)
                    isLoadingLiveData.setValue(false)
                }
            }
        }
    }

    private fun fetchUniversity(universityId: String?) {
        hasUniversityLiveData.setValue(true)
        viewModelScope.launch {
            try {
                val uni = withContext(Dispatchers.IO) {
                    universityRepository.getUniversityById(universityId).await()
                }
                resolveUniversityLocation(uni!!)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.w(TAG, "Lỗi tải trường học: " + error.message)
                val user = currentUserLiveData.getValue()
                val fallback = University()
                fallback.id = universityId
                fallback.name =
                    if (user != null && user.universityName != null) user.universityName else "Trường của bạn"
                fallback.shortName =
                    if (user != null && user.universityShortName != null) user.universityShortName else ""
                resolveUniversityLocation(fallback)
            }
        }
    }

    private fun resolveUniversityLocation(uni: University) {
        val lat = uni.latitude
        val lng = uni.longitude

        if (lat == null || lng == null || (lat == 0.0 && lng == 0.0)) {
            // Thử forward geocoding từ địa chỉ hoặc tên trường
            val address = if (uni.address != null && !uni.address!!.trim { it <= ' ' }.isEmpty())
                uni.address
            else
                uni.name
            val geocoded = GeocodingHelper.getLatLngFromAddressSync(context, address)
            if (geocoded != null) {
                uni.latitude = geocoded.latitude
                uni.longitude = geocoded.longitude
            } else {
                // Tọa độ mặc định trung tâm nếu không tìm thấy (Đại học GTVT / Cầu Giấy Hà Nội)
                uni.latitude = 21.0285
                uni.longitude = 105.8048
            }
        }

        universityLiveData.setValue(uni)
        loadNearbyPlaces(uni.latitude!!, uni.longitude!!)
    }

    private fun loadNearbyPlaces(uniLat: Double, uniLng: Double) {
        // Tìm kiếm các địa điểm trong bán kính 1000m qua PlaceRepository
        viewModelScope.launch {
            try {
                val places = withContext(Dispatchers.IO) {
                    placeRepository.getPlacesWithFallback(uniLat, uniLng, 1000.0).await()
                }
                val result: MutableList<Place?> = ArrayList<Place?>()
                if (places != null) {
                    for (p in places) {
                        if (p == null || p.lat == null || p.lon == null) continue
                        if (p.name == null || p.name!!.trim { it <= ' ' }.length < 2) continue
                        if (!isFoodPlace(p)) continue

                        val distKm =
                            LocationUtils.calculateDistance(uniLat, uniLng, p.lat, p.lon)
                        if (distKm <= MAX_RADIUS_KM) {
                            result.add(p)
                        }
                    }

                    // Cứu cánh: Nếu trong bán kính 1km chưa có quán (hoặc mạng Overpass chậm),
                    // mở rộng lấy các quán lân cận gần nhất trong phạm vi để không bị màn hình trống
                    if (result.isEmpty()) {
                        for (p in places) {
                            if (p == null || p.lat == null || p.lon == null) continue
                            if (p.name == null || p.name!!.trim { it <= ' ' }.length < 2) continue
                            if (!isFoodPlace(p)) continue
                            result.add(p)
                        }
                    }

                    // Sắp xếp gần nhất trước
                    result.sortWith(Comparator.comparingDouble<Place?>(ToDoubleFunction { p: Place? ->
                        LocationUtils.calculateDistance(
                            uniLat,
                            uniLng,
                            p!!.lat,
                            p.lon
                        )
                    }))
                }

                allPlacesLiveData.setValue(result)
                applyFilter(currentCategoryId)
                isLoadingLiveData.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Lỗi tải quán quanh trường: ", error)
                allPlacesLiveData.setValue(ArrayList<Place?>())
                filteredPlacesLiveData.setValue(ArrayList<Place?>())
                isLoadingLiveData.setValue(false)
                errorMessageLiveData.setValue("Không thể tải danh sách quán quanh trường")
            }
        }
    }

    fun applyFilter(categoryId: String?) {
        this.currentCategoryId = categoryId
        val all = allPlacesLiveData.getValue()
        if (all == null || all.isEmpty()) {
            filteredPlacesLiveData.setValue(ArrayList<Place?>())
            return
        }

        if (categoryId.isNullOrBlank()) {
            filteredPlacesLiveData.setValue(ArrayList<Place?>(all))
            return
        }

        val categoryName = categoriesLiveData.value
            ?.firstOrNull { it.categoryId == categoryId }
            ?.categoryName

        val filtered: MutableList<Place?> = ArrayList<Place?>()
        for (p in all) {
            if (PlaceUiMapper.matchesBackendCategory(p, categoryId, categoryName)) {
                filtered.add(p)
            }
        }
        filteredPlacesLiveData.setValue(filtered)
    }

    private fun isFoodPlace(place: Place?): Boolean {
        return PlaceUiMapper.isFoodPlace(place)
    }

    companion object {
        private const val TAG = "UniNearbyVM"
        const val MAX_RADIUS_KM: Double = 1.0 // Bán kính tối đa 1.0 km
    }
}
