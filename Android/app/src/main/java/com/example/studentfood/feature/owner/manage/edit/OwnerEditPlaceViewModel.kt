package com.example.studentfood.feature.owner.manage.edit

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.GeocodingHelper.AddressListener
import com.example.studentfood.data.remote.datasource.OwnerRemoteDataSource
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.min
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class OwnerEditPlaceViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases,
    private val userRepository: UserRepository,
    private val ownerRemoteDataSource: OwnerRemoteDataSource,
    private val storageDataSource: StorageDataSource,
    @ApplicationContext context: Context
) : ViewModel() {
    private val geocodingHelper: GeocodingHelper = GeocodingHelper(context)

    private val placeLiveData = MutableLiveData<Place?>()
    private val categoriesLiveData = MutableLiveData<MutableList<Category?>?>()
    private val saveSuccess = MutableLiveData<Boolean?>()
    private val error = MutableLiveData<String?>()
    private val isLoading = MutableLiveData<Boolean?>()

    private val avatarUri = MutableLiveData<String?>("")
    @JvmField
    val bannerUris: MutableLiveData<MutableList<String?>?> = MutableLiveData<MutableList<String?>?>(
        ArrayList()
    )

    private val locationChangeRequest = MutableLiveData<Map<String, Any>?>()
    private val locationChangeMessage = MutableLiveData<String?>()

    init {
        loadCategories()
    }

    fun loadPlace(placeId: String?, isCreateMode: Boolean) {
        if (isCreateMode) {
            val newPlace = Place()
            val id = "RES_" + System.currentTimeMillis()
            newPlace.placeId = id
            newPlace.type = Place.PlaceType.RESTAURANT
            newPlace.spotType = "FIXED_SHOP"
            newPlace.liveStatus = "SELLING_NOW"
            newPlace.verificationStatus = Place.VerificationStatus.PENDING
            newPlace.isActive = true
            newPlace.createdAt = System.currentTimeMillis()
            newPlace.updatedAt = System.currentTimeMillis()
            placeLiveData.value = newPlace
        } else {
            isLoading.value = true
            viewModelScope.launch {
                try {
                    val place = withContext(Dispatchers.IO) {
                        placeUseCases.getPlaceById(placeId).await()
                    }
                    placeLiveData.value = place
                    if (place?.images != null) {
                        avatarUri.value = place.images!!.firstOrNull {
                            it?.type == Image.ImageType.AVATAR
                        }?.let { it.url ?: it.getImageValue() } ?: ""

                        val banners = ArrayList<String?>()
                        for (img in place.images!!) {
                            if (img?.type == Image.ImageType.BANNER) {
                                banners.add(img.url ?: img.getImageValue())
                            }
                        }
                        bannerUris.value = banners
                    }
                    loadLocationChangeRequest()
                    isLoading.value = false
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    error.value = "Không thể tải thông tin quán: ${throwable.message.orEmpty()}"
                    isLoading.value = false
                }
            }
        }
    }

    fun loadLocationChangeRequest() {
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.getLatestLocationChangeRequest().await()
                }
                locationChangeRequest.value = if (res.isNullOrEmpty()) null else res
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore if none exists
            }
        }
    }

    fun submitLocationChangeRequest(address: String, lat: Double, lng: Double, reason: String) {
        val trimmedAddress = address.trim()
        if (trimmedAddress.isEmpty()) {
            error.value = "Vui lòng nhập địa chỉ mới"
            return
        }
        isLoading.value = true
        viewModelScope.launch {
            try {
                val payload = HashMap<String, Any>()
                payload["address"] = trimmedAddress
                payload["latitude"] = lat
                payload["longitude"] = lng
                if (reason.trim().isNotEmpty()) {
                    payload["reason"] = reason.trim()
                }
                val res = withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.submitLocationChangeRequest(payload).await()
                }
                locationChangeRequest.value = if (res.isNullOrEmpty()) null else res
                locationChangeMessage.value = "Đã gửi yêu cầu đổi địa chỉ lên Admin xét duyệt!"
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.value = throwable.message ?: "Không thể gửi yêu cầu đổi địa chỉ"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun cancelLocationChangeRequest() {
        isLoading.value = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ownerRemoteDataSource.cancelLocationChangeRequest().await()
                }
                locationChangeRequest.value = null
                locationChangeMessage.value = "Đã hủy yêu cầu đổi địa chỉ"
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.value = throwable.message ?: "Không thể hủy yêu cầu đổi địa chỉ"
            } finally {
                isLoading.value = false
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    placeUseCases.getActiveCategories().await()
                }
                categoriesLiveData.value = value?.toMutableList()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.value = "Không thể tải danh mục: ${throwable.message.orEmpty()}"
            }
        }
    }

    fun savePlace(
        isCreateMode: Boolean,
        name: String?,
        description: String?,
        phone: String?,
        website: String?,
        address: String?,
        landmarkHint: String?,
        selectedCategory: Category?,
        placeType: Place.PlaceType,
        spotType: String,
        openingHours: String?,
        timeSlots: List<String>,
        liveStatus: String,
        groupFriendly: Boolean,
        studyFriendly: Boolean,
        amenities: MutableList<String?>?,
        capacity: Int
    ) {
        val place = placeLiveData.value ?: return

        val trimmedName = name?.trim().orEmpty()
        if (trimmedName.isEmpty()) {
            error.value = "Tên quán không được để trống"
            return
        }

        place.name = trimmedName
        place.description = description?.trim()
        place.phone = phone?.trim()
        place.website = website?.trim()
        if (isCreateMode && !address.isNullOrBlank()) {
            place.address = address.trim()
        }
        place.landmarkHint = landmarkHint?.trim()?.takeIf { it.isNotEmpty() }
        place.type = placeType
        place.spotType = spotType
        place.openingHours = openingHours?.takeIf { it.isNotBlank() } ?: "08:00 - 22:00"
        place.timeSlots = ArrayList(timeSlots)
        place.liveStatus = liveStatus
        place.isActive = liveStatus == "SELLING_NOW"
        place.groupFriendly = groupFriendly
        place.studyFriendly = studyFriendly

        val finalAmenities = ArrayList<String>()
        amenities?.filterNotNull()?.forEach { item ->
            if (item.isNotBlank() && !item.startsWith("Sức chứa:")) {
                finalAmenities.add(item)
            }
        }
        if (capacity > 0) {
            finalAmenities.add("Sức chứa: $capacity người")
        }
        place.setAmenities(ArrayList<String?>(finalAmenities))

        if (place.locationId.isNullOrEmpty()) {
            place.locationId = "LOC_${place.placeId}"
        }
        if (place.ownerId.isNullOrEmpty()) {
            val currentUser = userRepository.getCurrentUser()
            if (!currentUser?.userId.isNullOrEmpty()) {
                place.ownerId = currentUser!!.userId
            }
        }
        if (selectedCategory != null) {
            place.cuisine = selectedCategory.categoryName
        }

        isLoading.value = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val pid = place.placeId ?: "place"
                    // 1. Upload local avatar if picked from device
                    var resolvedAvatar = avatarUri.value?.trim().orEmpty()
                    if (resolvedAvatar.startsWith("content://") || resolvedAvatar.startsWith("file://")) {
                        val path = "places/$pid/avatar_${UUID.randomUUID()}.jpg"
                        resolvedAvatar = storageDataSource.uploadImage(path, Uri.parse(resolvedAvatar)).await()
                    }

                    // 2. Upload any local banner images picked from device
                    val resolvedBanners = ArrayList<String>()
                    val rawBanners = bannerUris.value.orEmpty().filterNotNull()
                    for (b in rawBanners) {
                        val trimmed = b.trim()
                        if (trimmed.isEmpty()) continue
                        if (trimmed.startsWith("content://") || trimmed.startsWith("file://")) {
                            val path = "places/$pid/banner_${UUID.randomUUID()}.jpg"
                            val uploaded = storageDataSource.uploadImage(path, Uri.parse(trimmed)).await()
                            if (uploaded.isNotBlank()) resolvedBanners.add(uploaded)
                        } else {
                            resolvedBanners.add(trimmed)
                        }
                    }

                    // 3. Build local Place image list (strictly separated avatar vs banners)
                    val finalImages = ArrayList<Image?>()
                    if (resolvedAvatar.isNotEmpty()) {
                        finalImages.add(createImage(place.placeId, resolvedAvatar, Image.ImageType.AVATAR, 0))
                    }
                    resolvedBanners.forEachIndexed { idx, url ->
                        finalImages.add(createImage(place.placeId, url, Image.ImageType.BANNER, idx + 1))
                    }
                    place.setImages(finalImages)
                    place.updatedAt = System.currentTimeMillis()

                    // 4. Persist to Spring Boot Backend if editing an existing owned place
                    if (!isCreateMode) {
                        val req = HashMap<String, Any>()
                        req["name"] = trimmedName
                        req["description"] = place.description.orEmpty()
                        req["phoneNumber"] = place.phone.orEmpty()
                        req["website"] = place.website.orEmpty()
                        req["landmarkHint"] = place.landmarkHint.orEmpty()
                        req["openingHours"] = place.openingHours.orEmpty()
                        req["timeSlots"] = timeSlots.joinToString(", ")
                        req["liveStatus"] = liveStatus
                        req["type"] = placeType.name
                        req["spotType"] = spotType
                        if (!place.cuisine.isNullOrBlank()) {
                            req["cuisine"] = place.cuisine!!
                        }
                        req["groupFriendly"] = groupFriendly
                        req["studyFriendly"] = studyFriendly
                        req["amenities"] = finalAmenities
                        req["avatarUrl"] = resolvedAvatar
                        req["coverUrl"] = resolvedBanners.firstOrNull().orEmpty()
                        req["photos"] = resolvedBanners

                        ownerRemoteDataSource.updateOwnerPlace(req).await()
                    }

                    // 5. Update in-memory cache immediately
                    placeUseCases.savePlace(place).await()
                }
                saveSuccess.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.value = "Lưu thất bại: ${throwable.message.orEmpty()}"
            } finally {
                isLoading.value = false
            }
        }
    }

    private fun createImage(
        placeId: String?,
        url: String?,
        type: Image.ImageType,
        sortOrder: Int
    ): Image {
        val image = Image()
        image.imageId = "${placeId}_${type.name}_${UUID.randomUUID()}"
        image.refId = placeId
        image.refType = Image.RefType.PLACE
        image.setImageValue(url)
        image.url = url
        image.source =
            if (url != null && url.startsWith("content://")) Image.ImageSource.LOCAL else Image.ImageSource.URL
        image.type = type
        image.isPrimary = type == Image.ImageType.AVATAR
        image.sortOrder = sortOrder
        image.updatedAt = System.currentTimeMillis()
        return image
    }

    fun setAvatarUri(uri: String?) {
        avatarUri.value = uri
    }

    fun addBanners(uris: MutableList<String?>?) {
        val current: MutableList<String?> =
            if (bannerUris.value != null) ArrayList(bannerUris.value!!) else ArrayList()
        val available = 5 - current.size

        if (available > 0 && uris != null) {
            current.addAll(uris.subList(0, min(uris.size, available)))
            bannerUris.value = current
        }
    }

    fun removeBanner(position: Int) {
        val current: MutableList<String?> =
            if (bannerUris.value != null) ArrayList(bannerUris.value!!) else ArrayList()
        if (position >= 0 && position < current.size) {
            current.removeAt(position)
            bannerUris.value = current
        }
    }

    fun updateLocation(lat: Double, lng: Double, address: String?) {
        val place = placeLiveData.value
        if (place != null) {
            place.lat = lat
            place.lon = lng

            if (!address.isNullOrBlank()) {
                place.address = address.trim()
                placeLiveData.value = place
            } else {
                geocodingHelper.getAddress(
                    LatLng(lat, lng),
                    AddressListener { resultAddress: String? ->
                        if (resultAddress != null) {
                            place.address = resultAddress
                        }
                        placeLiveData.value = place
                    })
            }
        }
    }

    fun getPlaceLiveData(): LiveData<Place?> = placeLiveData
    fun getCategoriesLiveData(): LiveData<MutableList<Category?>?> = categoriesLiveData
    fun getSaveSuccess(): LiveData<Boolean?> = saveSuccess
    fun getError(): LiveData<String?> = error
    fun getIsLoading(): LiveData<Boolean?> = isLoading
    fun getAvatarUri(): LiveData<String?> = avatarUri
    fun getLocationChangeRequest(): LiveData<Map<String, Any>?> = locationChangeRequest
    fun getLocationChangeMessage(): LiveData<String?> = locationChangeMessage

    fun clearError() {
        error.value = null
    }

    fun clearLocationChangeMessage() {
        locationChangeMessage.value = null
    }

    fun consumeSaveSuccess() {
        saveSuccess.value = false
    }
}
