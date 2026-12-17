package com.example.studentfood.feature.owner.manage.edit

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.GeocodingHelper.AddressListener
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
    @ApplicationContext context: Context
) : ViewModel() {
    private val geocodingHelper: GeocodingHelper

    private val placeLiveData = MutableLiveData<Place?>()
    private val categoriesLiveData = MutableLiveData<MutableList<Category?>?>()
    private val saveSuccess = MutableLiveData<Boolean?>()
    private val error = MutableLiveData<String?>()
    private val isLoading = MutableLiveData<Boolean?>()

    private val avatarUri = MutableLiveData<String?>("")
    @JvmField
    val bannerUris: MutableLiveData<MutableList<String?>?> = MutableLiveData<MutableList<String?>?>(
        ArrayList<String?>()
    )
    private val descriptionImages = MutableLiveData<MutableList<Image?>?>(ArrayList())

    init {
        this.geocodingHelper = GeocodingHelper(context)
        loadCategories()
    }

    fun loadPlace(placeId: String?, isCreateMode: Boolean) {
        if (isCreateMode) {
            val newPlace = Place()
            val id = "RES_" + System.currentTimeMillis()
            newPlace.placeId = id
            newPlace.type = Place.PlaceType.RESTAURANT
            newPlace.verificationStatus = Place.VerificationStatus.PENDING
            newPlace.isActive = true
            newPlace.createdAt = System.currentTimeMillis()
            newPlace.updatedAt = System.currentTimeMillis()
            placeLiveData.setValue(newPlace)
        } else {
            isLoading.setValue(true)
            viewModelScope.launch {
                try {
                    val place = withContext(Dispatchers.IO) {
                        placeUseCases.getPlaceById(placeId).await()
                    }
                    placeLiveData.setValue(place)
                    if (place!!.images != null) {
                        avatarUri.setValue(
                            place.images!!.stream()
                                .filter { img: Image? -> img!!.type == Image.ImageType.AVATAR }
                                .map<String?> { img: Image? -> if (img!!.url != null) img.url else img.getImageValue() }
                                .findFirst().orElse("")
                        )

                        val banners: MutableList<String?> = ArrayList<String?>()
                        for (img in place.images) {
                            if (img!!.type == Image.ImageType.BANNER) {
                                banners.add(if (img.url != null) img.url else img.getImageValue())
                            }
                        }
                        bannerUris.setValue(banners)

                        val descImages: MutableList<Image?> = ArrayList<Image?>()
                        for (img in place.images) {
                            if (img!!.type == Image.ImageType.DESCRIPTION || img.type == Image.ImageType.VIDEO) {
                                descImages.add(img)
                            }
                        }
                        descriptionImages.setValue(descImages)
                    }
                    isLoading.setValue(false)
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    error.setValue("Không thể tải thông tin quán: " + throwable.message)
                    isLoading.setValue(false)
                }
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    placeUseCases.getActiveCategories().await()
                }
                categoriesLiveData.setValue(value?.toMutableList())
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue("Không thể tải danh mục: " + throwable.message)
            }
        }
    }

    /**
     * Đồng bộ chính xác với OwnerEditPlaceFragment.
     */
    fun savePlace(
        name: String?, description: String?, phone: String?, website: String?,
        address: String?, selectedCategory: Category?, openingHours: String?,
        scheduleType: String?, amenities: MutableList<String?>?, capacity: Int
    ) {
        val place = placeLiveData.getValue()
        if (place == null) return

        if (name == null || name.trim { it <= ' ' }.isEmpty()) {
            error.setValue("Tên quán không được để trống")
            return
        }

        place.name = name.trim { it <= ' ' }
        place.description = description
        place.phone = phone
        place.website = website
        place.address = address
        place.openingHours = if (openingHours != null) openingHours else "08:00 - 22:00"
        place.statusNote = scheduleType

        val finalAmenities: MutableList<String?> =
            if (amenities != null) ArrayList<String?>(amenities) else ArrayList<String?>()
        if (capacity > 0 && !finalAmenities.contains("Sức chứa: " + capacity + " người")) {
            finalAmenities.add("Sức chứa: " + capacity + " người")
        }
        place.setAmenities(finalAmenities)

        if (place.locationId == null || place.locationId!!.isEmpty()) {
            place.locationId = "LOC_" + place.placeId
        }

        // Gán ownerId từ session đăng nhập
        if (place.ownerId == null || place.ownerId!!.isEmpty()) {
            val currentUser = userRepository.getCurrentUser()
            if (currentUser != null && currentUser.userId != null) {
                place.ownerId = currentUser.userId
            }
        }

        if (selectedCategory != null) {
            place.cuisine = selectedCategory.categoryName
        }

        // Tập hợp hình ảnh (Avatar, Banner, Description Media)
        val finalImages: MutableList<Image?> = ArrayList<Image?>()
        val avatar = avatarUri.getValue()
        if (avatar != null && !avatar.isEmpty()) {
            finalImages.add(createImage(place.placeId, avatar, Image.ImageType.AVATAR, 0))
        }

        val banners = bannerUris.getValue()
        if (banners != null) {
            for (i in banners.indices) {
                finalImages.add(
                    createImage(
                        place.placeId,
                        banners.get(i),
                        Image.ImageType.BANNER,
                        i + 1
                    )
                )
            }
        }

        val descMedia = descriptionImages.getValue()
        if (descMedia != null) {
            for (i in descMedia.indices) {
                val img = descMedia.get(i) ?: continue
                finalImages.add(
                    createImage(
                        place.placeId,
                        if (img.url != null) img.url else img.getImageValue(),
                        img.type!!,
                        i + 2
                    )
                )
            }
        }
        place.setImages(finalImages)
        place.updatedAt = System.currentTimeMillis()

        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    placeUseCases.savePlace(place).await()
                }
                saveSuccess.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue("Lưu thất bại: " + throwable.message)
            } finally {
                isLoading.setValue(false)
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
        image.imageId = placeId + "_" + type.name + "_" + UUID.randomUUID().toString()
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
        avatarUri.setValue(uri)
    }

    fun addBanners(uris: MutableList<String?>?) {
        val current: MutableList<String?> =
            if (bannerUris.getValue() != null) ArrayList<String?>(bannerUris.getValue()) else ArrayList<String?>()
        val available = 5 - current.size

        if (available > 0 && uris != null) {
            current.addAll(uris.subList(0, min(uris.size, available)))
            bannerUris.setValue(current)
        }
    }

    fun removeBanner(position: Int) {
        val current: MutableList<String?> =
            if (bannerUris.getValue() != null) ArrayList<String?>(bannerUris.getValue()) else ArrayList<String?>()
        if (position >= 0 && position < current.size) {
            current.removeAt(position)
            bannerUris.setValue(current)
        }
    }

    fun addDescriptionMedia(uris: MutableList<Uri>?, resolver: ContentResolver?) {
        val current: MutableList<Image?> =
            if (descriptionImages.getValue() != null) ArrayList<Image?>(descriptionImages.getValue()) else ArrayList<Image?>()
        var currentImages =
            current.stream().filter { i: Image? -> i!!.type == Image.ImageType.DESCRIPTION }.count()
                .toInt()
        var currentVideos =
            current.stream().filter { i: Image? -> i!!.type == Image.ImageType.VIDEO }.count()
                .toInt()

        if (uris != null) {
            for (uri in uris) {
                val mimeType = if (resolver != null) resolver.getType(uri) else null
                if (mimeType != null && mimeType.startsWith("video/")) {
                    if (currentVideos < 1) {
                        val video = Image()
                        video.setImageValue(uri.toString())
                        video.url = uri.toString()
                        video.type = Image.ImageType.VIDEO
                        current.add(video)
                        currentVideos++
                    }
                } else {
                    if (currentImages < 5) {
                        val image = Image()
                        image.setImageValue(uri.toString())
                        image.url = uri.toString()
                        image.type = Image.ImageType.DESCRIPTION
                        current.add(image)
                        currentImages++
                    }
                }
            }
        }
        descriptionImages.setValue(current)
    }

    fun removeDescriptionMedia(position: Int) {
        val current: MutableList<Image?> =
            if (descriptionImages.getValue() != null) ArrayList<Image?>(descriptionImages.getValue()) else ArrayList<Image?>()
        if (position >= 0 && position < current.size) {
            current.removeAt(position)
            descriptionImages.setValue(current)
        }
    }

    fun updateLocation(lat: Double, lng: Double, address: String?) {
        val place = placeLiveData.getValue()
        if (place != null) {
            place.lat = lat
            place.lon = lng

            if (address != null && !address.trim { it <= ' ' }.isEmpty()) {
                place.address = address
                placeLiveData.setValue(place)
            } else {
                // Tự động lấy địa chỉ nếu truyền vào trống
                geocodingHelper.getAddress(
                    LatLng(lat, lng),
                    AddressListener { resultAddress: String? ->
                        if (resultAddress != null) {
                            place.address = resultAddress
                        }
                        placeLiveData.setValue(place)
                    })
            }
        }
    }

    fun getPlaceLiveData(): LiveData<Place?> {
        return placeLiveData
    }

    fun getCategoriesLiveData(): LiveData<MutableList<Category?>?> {
        return categoriesLiveData
    }

    fun getSaveSuccess(): LiveData<Boolean?> {
        return saveSuccess
    }

    fun getError(): LiveData<String?> {
        return error
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getAvatarUri(): LiveData<String?> {
        return avatarUri
    }

    fun getDescriptionImages(): LiveData<MutableList<Image?>?> {
        return descriptionImages
    }

    fun clearError() {
        error.setValue(null)
    }

    fun consumeSaveSuccess() {
        saveSuccess.setValue(false)
    }
}