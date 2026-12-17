package com.example.studentfood.feature.place.place_detail.suggest

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.place.PlaceSuggestion
import com.example.studentfood.domain.repository.user.UserRepository
import kotlin.math.min

data class PickedLocationResult(
    val latitude: Double,
    val longitude: Double,
    val address: String?
)

@Composable
fun SuggestPlaceRoute(
    viewModel: SuggestPlaceViewModel,
    userRepository: UserRepository,
    pickedLocation: PickedLocationResult?,
    onPickedLocationConsumed: () -> Unit,
    onOpenLocationPicker: (lat: Double?, lng: Double?, address: String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val vmState by remember(viewModel) { viewModel.getUiState().asFlow() }
        .collectAsState(initial = SuggestPlaceViewModel.UiState.IDLE)
    val vmError by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    var uiState by remember { mutableStateOf(SuggestPlaceUiState()) }

    // Apply location returned from LocationPickerFragment
    LaunchedEffect(pickedLocation) {
        val loc = pickedLocation ?: return@LaunchedEffect
        uiState = uiState.copy(
            latitude = loc.latitude,
            longitude = loc.longitude,
            address = loc.address?.takeIf { it.isNotBlank() } ?: uiState.address,
            addressError = null
        )
        onPickedLocationConsumed()
    }

    // Observe submit state
    LaunchedEffect(vmState) {
        when (vmState) {
            SuggestPlaceViewModel.UiState.LOADING -> {
                uiState = uiState.copy(isSubmitting = true)
            }
            SuggestPlaceViewModel.UiState.SUCCESS -> {
                uiState = uiState.copy(isSubmitting = false)
                Toast.makeText(
                    context,
                    "Đề xuất đã được gửi thành công! Admin sẽ xem xét trong thời gian sớm nhất.",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetState()
                onNavigateBack()
            }
            SuggestPlaceViewModel.UiState.ERROR -> {
                uiState = uiState.copy(isSubmitting = false)
                if (!vmError.isNullOrBlank()) {
                    Toast.makeText(context, vmError, Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                uiState = uiState.copy(isSubmitting = false)
            }
        }
    }

    val singleImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && uiState.selectedImages.size < MAX_SUGGEST_IMAGES) {
            uiState = uiState.copy(selectedImages = uiState.selectedImages + uri)
        }
    }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(MAX_SUGGEST_IMAGES)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val remaining = MAX_SUGGEST_IMAGES - uiState.selectedImages.size
        val toAdd = uris.take(min(uris.size, remaining.coerceAtLeast(0)))
        if (toAdd.isNotEmpty()) {
            uiState = uiState.copy(selectedImages = uiState.selectedImages + toAdd)
        }
        if (uris.size > remaining) {
            Toast.makeText(context, "Chỉ có thể thêm tối đa $MAX_SUGGEST_IMAGES ảnh", Toast.LENGTH_SHORT).show()
        }
    }

    SuggestPlaceScreen(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onPlaceNameChange = { uiState = uiState.copy(placeName = it, placeNameError = null) },
        onPlaceTypeChange = { uiState = uiState.copy(placeType = it) },
        onAddressChange = { uiState = uiState.copy(address = it, addressError = null) },
        onOpenLocationPicker = {
            onOpenLocationPicker(
                uiState.latitude,
                uiState.longitude,
                uiState.address.takeIf { it.isNotBlank() }
            )
        },
        onPhoneChange = { uiState = uiState.copy(phone = it, phoneError = null) },
        onWebsiteChange = { uiState = uiState.copy(website = it, websiteError = null) },
        onOpeningHoursChange = { uiState = uiState.copy(openingHours = it) },
        onCuisineChange = { uiState = uiState.copy(cuisine = it) },
        onDescriptionChange = { uiState = uiState.copy(description = it) },
        onAddImagesClick = {
            val remaining = MAX_SUGGEST_IMAGES - uiState.selectedImages.size
            if (remaining <= 0) {
                Toast.makeText(context, "Đã đạt tối đa $MAX_SUGGEST_IMAGES ảnh", Toast.LENGTH_SHORT).show()
            } else {
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                if (remaining == 1) {
                    singleImagePicker.launch(request)
                } else {
                    multiImagePicker.launch(request)
                }
            }
        },
        onRemoveImage = { idx ->
            if (idx in uiState.selectedImages.indices) {
                val updated = uiState.selectedImages.toMutableList().apply { removeAt(idx) }
                uiState = uiState.copy(selectedImages = updated)
            }
        },
        onToggleFeature = { key ->
            val updated = if (uiState.selectedFeatures.contains(key)) {
                uiState.selectedFeatures - key
            } else {
                uiState.selectedFeatures + key
            }
            uiState = uiState.copy(selectedFeatures = updated)
        },
        onSubmitClick = {
            val placeName = uiState.placeName.trim()
            val address = uiState.address.trim()
            val phone = uiState.phone.trim()
            val website = uiState.website.trim()
            val openingHours = uiState.openingHours.trim()
            val cuisine = uiState.cuisine.trim()
            val description = uiState.description.trim()

            var nameErr: String? = null
            var addrErr: String? = null
            var phoneErr: String? = null
            var webErr: String? = null
            var valid = true

            if (placeName.isEmpty()) {
                nameErr = "Vui lòng nhập tên địa điểm"
                valid = false
            }
            if (address.isEmpty()) {
                addrErr = "Vui lòng nhập địa chỉ"
                valid = false
            }
            if (uiState.latitude == null || uiState.longitude == null) {
                Toast.makeText(context, "Vui lòng chọn vị trí trên bản đồ", Toast.LENGTH_SHORT).show()
                valid = false
            }
            if (phone.isNotEmpty() && !phone.matches("^[0-9]{10,15}$".toRegex())) {
                phoneErr = "Số điện thoại không hợp lệ"
                valid = false
            }
            if (website.isNotEmpty() && !isValidWebsite(website)) {
                webErr = "Website không hợp lệ"
                valid = false
            }

            uiState = uiState.copy(
                placeNameError = nameErr,
                addressError = addrErr,
                phoneError = phoneErr,
                websiteError = webErr
            )
            if (!valid) return@SuggestPlaceScreen

            val userId = userRepository.getCurrentUserId()
            if (userId.isNullOrBlank()) {
                Toast.makeText(context, "Vui lòng đăng nhập để đề xuất địa điểm", Toast.LENGTH_SHORT).show()
                return@SuggestPlaceScreen
            }

            val featuresList = uiState.selectedFeatures.mapTo(ArrayList<String?>()) { it }
            val imageUris = uiState.selectedImages.mapTo(ArrayList<String?>()) { it.toString() }

            val suggestion = PlaceSuggestion().apply {
                suggestedBy = userId
                setPlaceName(placeName)
                if (uiState.placeType.isNotBlank()) {
                    placeType = uiState.placeType.trim()
                }
                this.address = address
                latitude = uiState.latitude
                longitude = uiState.longitude
                this.phone = phone.ifEmpty { null }
                this.website = website.ifEmpty { null }
                this.openingHours = openingHours.ifEmpty { null }
                this.cuisine = cuisine.ifEmpty { null }
                this.description = description.ifEmpty { null }
                setFeatures(featuresList.ifEmpty { null })
                setImages(imageUris.ifEmpty { null })
            }

            viewModel.submitSuggestion(suggestion)
        }
    )
}

private fun isValidWebsite(url: String): Boolean {
    return url.matches("^(http|https)://.*$".toRegex()) ||
        url.matches("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$".toRegex())
}
