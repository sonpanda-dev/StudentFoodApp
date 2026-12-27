package com.example.studentfood.feature.owner.manage.edit

import android.Manifest
import android.app.TimePickerDialog
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.asFlow
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.place_detail.suggest.PickedLocationResult
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import java.util.Locale

private val OWNER_AMENITY_OPTIONS = listOf(
    "Wi-Fi miễn phí",
    "Giao hàng tận nơi",
    "Điều hòa",
    "Chỗ đỗ xe máy",
    "Chỗ đỗ ô tô",
    "Tiền mặt",
    "Chuyển khoản / QR",
    "Quẹt thẻ"
)

private val OWNER_PLACE_TYPES = listOf(
    Place.PlaceType.RESTAURANT,
    Place.PlaceType.STREET_FOOD,
    Place.PlaceType.CAFE,
    Place.PlaceType.FAST_FOOD,
    Place.PlaceType.BAKERY,
    Place.PlaceType.CANTEEN,
    Place.PlaceType.CONVENIENCE
)

private val OWNER_SPOT_TYPES = listOf(
    "FIXED_SHOP" to "Quán cố định",
    "STREET_STALL" to "Quán vỉa hè",
    "MOBILE_CART" to "Xe đẩy lưu động"
)

private val OWNER_TIME_SLOTS = listOf("Sáng", "Trưa", "Chiều", "Tối", "Đêm")

private val OWNER_LIVE_STATUSES = listOf(
    "SELLING_NOW" to "Đang mở bán",
    "SOLD_OUT" to "Hết hàng",
    "CLOSED_TODAY" to "Hôm nay nghỉ"
)

@Composable
fun OwnerEditPlaceRoute(
    viewModel: OwnerEditPlaceViewModel,
    locationViewModel: LocationViewModel,
    placeId: String?,
    isCreateMode: Boolean,
    pickedLocation: PickedLocationResult?,
    onPickedLocationConsumed: () -> Unit,
    onOpenLocationPicker: (lat: Double?, lng: Double?, address: String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val geocodingHelper = remember(context) { GeocodingHelper(context) }

    val place by remember(viewModel) { viewModel.getPlaceLiveData().asFlow() }
        .collectAsState(initial = viewModel.getPlaceLiveData().value)
    val categoriesRaw by remember(viewModel) { viewModel.getCategoriesLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val avatarUri by remember(viewModel) { viewModel.getAvatarUri().asFlow() }
        .collectAsState(initial = viewModel.getAvatarUri().value)
    val bannersRaw by remember(viewModel) { viewModel.bannerUris.asFlow() }
        .collectAsState(initial = emptyList())
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val saveSuccess by remember(viewModel) { viewModel.getSaveSuccess().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)
    val locationChangeReq by remember(viewModel) { viewModel.getLocationChangeRequest().asFlow() }
        .collectAsState(initial = null)
    val locationChangeMsg by remember(viewModel) { viewModel.getLocationChangeMessage().asFlow() }
        .collectAsState(initial = null)

    val currentLocationFix by remember(locationViewModel) {
        locationViewModel.getCurrentLocationFix().asFlow()
    }.collectAsState(initial = null)

    // Form state
    var initializedForId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var selectedCategoryName by remember { mutableStateOf("") }
    var selectedPlaceType by remember { mutableStateOf(Place.PlaceType.RESTAURANT) }
    var spotType by remember { mutableStateOf("FIXED_SHOP") }
    var phone by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var landmarkHint by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var openTime by remember { mutableStateOf("08:00") }
    var closeTime by remember { mutableStateOf("22:00") }
    var selectedTimeSlots by remember { mutableStateOf<Set<String>>(emptySet()) }
    var liveStatus by remember { mutableStateOf("SELLING_NOW") }
    var groupFriendly by remember { mutableStateOf(false) }
    var studyFriendly by remember { mutableStateOf(false) }
    var selectedAmenities by remember { mutableStateOf<Set<String>>(emptySet()) }
    var capacityValue by remember { mutableIntStateOf(0) }
    var waitingForGps by remember { mutableStateOf(false) }

    // Location change request dialog state (for verified places)
    var showLocationChangeDialog by remember { mutableStateOf(false) }
    var pendingChangeAddress by remember { mutableStateOf("") }
    var pendingChangeLat by remember { mutableStateOf<Double?>(null) }
    var pendingChangeLng by remember { mutableStateOf<Double?>(null) }
    var pickingForLocationChange by remember { mutableStateOf(false) }

    var showBannerDialog by remember { mutableStateOf(false) }
    var showCapacityDialog by remember { mutableStateOf(false) }

    LaunchedEffect(placeId, isCreateMode) {
        viewModel.loadPlace(placeId, isCreateMode)
    }

    LaunchedEffect(place) {
        val p = place ?: return@LaunchedEffect
        val key = p.placeId ?: "new"
        if (initializedForId != key) {
            initializedForId = key
            name = p.name.orEmpty()
            selectedCategoryName = p.cuisine.orEmpty()
            selectedPlaceType = p.type ?: Place.PlaceType.RESTAURANT
            spotType = p.spotType?.takeIf { it.isNotBlank() } ?: "FIXED_SHOP"
            phone = p.phone.orEmpty()
            website = p.website.orEmpty()
            address = p.address.orEmpty()
            landmarkHint = p.landmarkHint.orEmpty()
            description = p.description.orEmpty()
            liveStatus = p.liveStatus?.takeIf { it.isNotBlank() }
                ?: if (p.isActive) "SELLING_NOW" else "CLOSED_TODAY"
            groupFriendly = p.groupFriendly
            studyFriendly = p.studyFriendly

            val rawSlots = p.timeSlots.orEmpty().filterNotNull()
                .flatMap { it.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            selectedTimeSlots = rawSlots.toSet()

            val hours = p.openingHours.orEmpty()
            if (hours.contains("-")) {
                val parts = hours.split("-")
                if (parts.size == 2) {
                    openTime = parts[0].trim().ifBlank { "08:00" }
                    closeTime = parts[1].trim().ifBlank { "22:00" }
                }
            }

            val amenitiesSet = mutableSetOf<String>()
            var cap = 0
            p.amenities.orEmpty().filterNotNull().forEach { a ->
                if (a.startsWith("Sức chứa:")) {
                    cap = a.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
                } else {
                    amenitiesSet.add(a)
                }
            }
            selectedAmenities = amenitiesSet
            capacityValue = cap
        } else if (isCreateMode && !p.address.isNullOrBlank() && p.address != address) {
            address = p.address.orEmpty()
        }
    }

    // Handle location picker result
    LaunchedEffect(pickedLocation) {
        val picked = pickedLocation ?: return@LaunchedEffect
        if (pickingForLocationChange) {
            pickingForLocationChange = false
            pendingChangeLat = picked.latitude
            pendingChangeLng = picked.longitude
            if (!picked.address.isNullOrBlank()) {
                pendingChangeAddress = picked.address
            } else {
                geocodingHelper.getAddress(LatLng(picked.latitude, picked.longitude)) { res ->
                    if (!res.isNullOrBlank()) pendingChangeAddress = res
                }
            }
            showLocationChangeDialog = true
        } else {
            viewModel.updateLocation(picked.latitude, picked.longitude, picked.address)
            if (!picked.address.isNullOrBlank()) {
                address = picked.address
            }
        }
        onPickedLocationConsumed()
    }

    // Handle GPS fix for create mode
    LaunchedEffect(currentLocationFix, waitingForGps) {
        if (waitingForGps && currentLocationFix != null) {
            waitingForGps = false
            val loc = currentLocationFix!!
            geocodingHelper.getAddress(LatLng(loc.latitude, loc.longitude)) { resultAddress ->
                val resolved = resultAddress?.takeIf { it.isNotBlank() }
                    ?: String.format(Locale.US, "%.6f, %.6f", loc.latitude, loc.longitude)
                address = resolved
                viewModel.updateLocation(loc.latitude, loc.longitude, resolved)
            }
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess == true) {
            Toast.makeText(
                context,
                if (isCreateMode) "Đã tạo quán ăn thành công!" else "Cập nhật thông tin quán thành công!",
                Toast.LENGTH_SHORT
            ).show()
            viewModel.consumeSaveSuccess()
            onNavigateBack()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    LaunchedEffect(locationChangeMsg) {
        if (!locationChangeMsg.isNullOrBlank()) {
            Toast.makeText(context, locationChangeMsg, Toast.LENGTH_LONG).show()
            viewModel.clearLocationChangeMessage()
        }
    }

    // Media pickers (device-only upload)
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) viewModel.setAvatarUri(uri.toString())
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addBanners(uris.map { it.toString() }.toMutableList())
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            waitingForGps = true
            locationViewModel.getCurrentLocation()
            Toast.makeText(context, "Đang xác định vị trí hiện tại...", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Cần quyền vị trí để tự động lấy tọa độ", Toast.LENGTH_SHORT).show()
        }
    }

    fun pickTime(isOpen: Boolean) {
        val current = if (isOpen) openTime else closeTime
        val parts = current.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: if (isOpen) 8 else 22
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val formatted = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
                if (isOpen) openTime = formatted else closeTime = formatted
            },
            h,
            m,
            true
        ).show()
    }

    val categories = remember(categoriesRaw) { categoriesRaw?.filterNotNull().orEmpty() }
    val bannerList = remember(bannersRaw) { bannersRaw?.filterNotNull().orEmpty() }

    OwnerEditPlaceScreen(
        title = if (isCreateMode) "Tạo mới cửa hàng" else "Cập nhật thông tin quán",
        isCreateMode = isCreateMode,
        isLoading = isLoading == true,
        avatarUri = avatarUri,
        banners = bannerList,
        name = name,
        selectedCategoryName = selectedCategoryName,
        categories = categories,
        selectedPlaceType = selectedPlaceType,
        spotType = spotType,
        phone = phone,
        website = website,
        address = address,
        landmarkHint = landmarkHint,
        locationChangeRequest = locationChangeReq,
        openTime = openTime,
        closeTime = closeTime,
        selectedTimeSlots = selectedTimeSlots,
        liveStatus = liveStatus,
        groupFriendly = groupFriendly,
        studyFriendly = studyFriendly,
        selectedAmenities = selectedAmenities,
        capacityValue = capacityValue,
        description = description,
        onBackClick = onNavigateBack,
        onChangeAvatarClick = {
            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onManageBannerClick = { showBannerDialog = true },
        onNameChange = { name = it },
        onCategorySelect = { cat -> selectedCategoryName = cat.categoryName.orEmpty() },
        onPlaceTypeSelect = { selectedPlaceType = it },
        onSpotTypeSelect = { spotType = it },
        onPhoneChange = { phone = it },
        onWebsiteChange = { website = it },
        onAddressChange = { address = it },
        onLandmarkHintChange = { landmarkHint = it },
        onPickFromMapClick = {
            pickingForLocationChange = false
            onOpenLocationPicker(
                place?.lat?.takeIf { it != 0.0 },
                place?.lon?.takeIf { it != 0.0 },
                address.takeIf { it.isNotBlank() }
            )
        },
        onUseCurrentLocationClick = {
            if (!LocationHelper.hasLocationPermission(context)) {
                gpsPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                waitingForGps = true
                locationViewModel.getCurrentLocation()
                Toast.makeText(context, "Đang xác định vị trí hiện tại...", Toast.LENGTH_SHORT).show()
            }
        },
        onOpenLocationChangeRequestClick = {
            pendingChangeAddress = address
            pendingChangeLat = place?.lat
            pendingChangeLng = place?.lon
            showLocationChangeDialog = true
        },
        onCancelLocationChangeRequestClick = {
            viewModel.cancelLocationChangeRequest()
        },
        onOpenTimeClick = { pickTime(true) },
        onCloseTimeClick = { pickTime(false) },
        onToggleTimeSlot = { slot ->
            selectedTimeSlots = if (selectedTimeSlots.contains(slot)) {
                selectedTimeSlots - slot
            } else {
                selectedTimeSlots + slot
            }
        },
        onLiveStatusSelect = { liveStatus = it },
        onGroupFriendlyChange = { groupFriendly = it },
        onStudyFriendlyChange = { studyFriendly = it },
        onToggleAmenity = { item ->
            selectedAmenities = if (selectedAmenities.contains(item)) {
                selectedAmenities - item
            } else {
                selectedAmenities + item
            }
        },
        onCapacityClick = { showCapacityDialog = true },
        onDescriptionChange = { description = it },
        onSaveClick = {
            val matchedCat = categories.firstOrNull {
                it.categoryName.equals(selectedCategoryName, ignoreCase = true)
            }
            val finalAmenities = selectedAmenities.mapTo(ArrayList<String?>()) { it }
            viewModel.savePlace(
                isCreateMode = isCreateMode,
                name = name.trim(),
                description = description.trim(),
                phone = phone.trim(),
                website = website.trim(),
                address = address.trim(),
                landmarkHint = landmarkHint.trim(),
                selectedCategory = matchedCat,
                placeType = selectedPlaceType,
                spotType = spotType,
                openingHours = "$openTime - $closeTime",
                timeSlots = selectedTimeSlots.toList(),
                liveStatus = liveStatus,
                groupFriendly = groupFriendly,
                studyFriendly = studyFriendly,
                amenities = finalAmenities,
                capacity = capacityValue
            )
        }
    )

    if (showBannerDialog) {
        BannerManagementDialog(
            banners = bannerList,
            onAddPhotos = {
                bannerPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDeleteBanner = { idx -> viewModel.removeBanner(idx) },
            onDismiss = { showBannerDialog = false }
        )
    }

    if (showCapacityDialog) {
        CapacityInputDialog(
            initialCapacity = capacityValue,
            onDismiss = { showCapacityDialog = false },
            onConfirm = { newVal ->
                capacityValue = newVal
                showCapacityDialog = false
            }
        )
    }

    if (showLocationChangeDialog) {
        LocationChangeRequestDialog(
            initialAddress = pendingChangeAddress,
            lat = pendingChangeLat ?: place?.lat ?: 21.0285,
            lng = pendingChangeLng ?: place?.lon ?: 105.8542,
            onPickOnMap = {
                showLocationChangeDialog = false
                pickingForLocationChange = true
                onOpenLocationPicker(
                    pendingChangeLat ?: place?.lat,
                    pendingChangeLng ?: place?.lon,
                    pendingChangeAddress.takeIf { it.isNotBlank() }
                )
            },
            onDismiss = { showLocationChangeDialog = false },
            onSubmit = { newAddr, reason ->
                val latVal = pendingChangeLat ?: place?.lat ?: 21.0285
                val lngVal = pendingChangeLng ?: place?.lon ?: 105.8542
                showLocationChangeDialog = false
                viewModel.submitLocationChangeRequest(newAddr, latVal, lngVal, reason)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun OwnerEditPlaceScreen(
    title: String,
    isCreateMode: Boolean,
    isLoading: Boolean,
    avatarUri: String?,
    banners: List<String>,
    name: String,
    selectedCategoryName: String,
    categories: List<Category>,
    selectedPlaceType: Place.PlaceType,
    spotType: String,
    phone: String,
    website: String,
    address: String,
    landmarkHint: String,
    locationChangeRequest: Map<String, Any>?,
    openTime: String,
    closeTime: String,
    selectedTimeSlots: Set<String>,
    liveStatus: String,
    groupFriendly: Boolean,
    studyFriendly: Boolean,
    selectedAmenities: Set<String>,
    capacityValue: Int,
    description: String,
    onBackClick: () -> Unit,
    onChangeAvatarClick: () -> Unit,
    onManageBannerClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onPlaceTypeSelect: (Place.PlaceType) -> Unit,
    onSpotTypeSelect: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onLandmarkHintChange: (String) -> Unit,
    onPickFromMapClick: () -> Unit,
    onUseCurrentLocationClick: () -> Unit,
    onOpenLocationChangeRequestClick: () -> Unit,
    onCancelLocationChangeRequestClick: () -> Unit,
    onOpenTimeClick: () -> Unit,
    onCloseTimeClick: () -> Unit,
    onToggleTimeSlot: (String) -> Unit,
    onLiveStatusSelect: (String) -> Unit,
    onGroupFriendlyChange: (Boolean) -> Unit,
    onStudyFriendlyChange: (Boolean) -> Unit,
    onToggleAmenity: (String) -> Unit,
    onCapacityClick: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var categoryDropdownOpen by remember { mutableStateOf(false) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingM),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                // SECTION 1: HÌNH ẢNH (BANNER + AVATAR TÁCH RIÊNG)
                EditSectionCard(title = "Hình ảnh cửa hàng") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(dimens.radiusM))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onManageBannerClick)
                    ) {
                        if (banners.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_camera),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Chạm để thêm ảnh bìa (tối đa 5 ảnh)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            val pagerState = rememberPagerState(pageCount = { banners.size })
                            LaunchedEffect(banners.size) {
                                if (banners.size > 1) {
                                    while (true) {
                                        delay(3000)
                                        val next = (pagerState.currentPage + 1) % banners.size
                                        pagerState.animateScrollToPage(next)
                                    }
                                }
                            }
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                AsyncImage(
                                    model = banners[page],
                                    contentDescription = "Banner ${page + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Surface(
                            onClick = onManageBannerClick,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(dimens.spacingS)
                        ) {
                            Text(
                                text = "Quản lý banner (${banners.size}/5)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingS))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        AsyncImage(
                            model = avatarUri?.takeIf { it.isNotBlank() } ?: R.drawable.img_place_default,
                            contentDescription = "Ảnh đại diện quán",
                            placeholder = painterResource(R.drawable.img_place_default),
                            error = painterResource(R.drawable.img_place_default),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(onClick = onChangeAvatarClick)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ảnh đại diện quán",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hiển thị trên thẻ quán và kết quả tìm kiếm",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onChangeAvatarClick,
                            shape = RoundedCornerShape(dimens.radiusM),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Đổi ảnh", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // SECTION 2: THÔNG TIN CƠ BẢN (LOẠI HÌNH + MÔ HÌNH + ẨM THỰC)
                EditSectionCard(title = "Thông tin cơ bản") {
                    StudentTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = "Tên nhà hàng / quán ăn *"
                    )

                    Text(
                        text = "Loại hình quán",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_PLACE_TYPES.forEach { pt ->
                            FilterChip(
                                selected = selectedPlaceType == pt,
                                onClick = { onPlaceTypeSelect(pt) },
                                label = {
                                    Text(
                                        text = pt.displayName ?: pt.name,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            )
                        }
                    }

                    Text(
                        text = "Mô hình mặt bằng",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_SPOT_TYPES.forEach { (key, label) ->
                            FilterChip(
                                selected = spotType.equals(key, ignoreCase = true),
                                onClick = { onSpotTypeSelect(key) },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        StudentTextField(
                            value = selectedCategoryName.ifBlank { "Chọn danh mục ẩm thực" },
                            onValueChange = {},
                            label = "Loại ẩm thực",
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { categoryDropdownOpen = true }
                        )
                        DropdownMenu(
                            expanded = categoryDropdownOpen,
                            onDismissRequest = { categoryDropdownOpen = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.categoryName.orEmpty()) },
                                    onClick = {
                                        categoryDropdownOpen = false
                                        onCategorySelect(cat)
                                    }
                                )
                            }
                        }
                    }
                }

                // SECTION 3: LIÊN HỆ & ĐỊA CHỈ
                EditSectionCard(title = "Liên hệ & Địa chỉ") {
                    StudentTextField(
                        value = phone,
                        onValueChange = onPhoneChange,
                        label = "Số điện thoại",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    StudentTextField(
                        value = website,
                        onValueChange = onWebsiteChange,
                        label = "Website / Fanpage",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                    )

                    if (isCreateMode) {
                        StudentTextField(
                            value = address,
                            onValueChange = onAddressChange,
                            label = "Địa chỉ chi tiết",
                            singleLine = false,
                            maxLines = 3
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                        ) {
                            OutlinedButton(
                                onClick = onPickFromMapClick,
                                shape = RoundedCornerShape(dimens.radiusM),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_map),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chọn bản đồ", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onUseCurrentLocationClick,
                                shape = RoundedCornerShape(dimens.radiusM),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_location),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Vị trí hiện tại", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    } else {
                        // Verified place: locked address + Admin-approved location change request flow
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimens.spacingM),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Địa chỉ đã xác minh",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = address.ifBlank { "Chưa cập nhật địa chỉ" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Để tránh sai lệch tọa độ bản đồ, việc đổi địa chỉ cần gửi yêu cầu để Admin xét duyệt.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                val reqStatus = locationChangeRequest?.get("status")?.toString()?.uppercase(Locale.ROOT)
                                val reqNewAddr = locationChangeRequest?.get("newAddress")?.toString()
                                    ?: locationChangeRequest?.get("address")?.toString()
                                if (reqStatus == "PENDING") {
                                    Surface(
                                        shape = RoundedCornerShape(dimens.radiusS),
                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Đang chờ Admin duyệt đổi địa chỉ:",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            if (!reqNewAddr.isNullOrBlank()) {
                                                Text(
                                                    text = reqNewAddr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                            TextButton(
                                                onClick = onCancelLocationChangeRequestClick,
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                            ) {
                                                Text("Hủy yêu cầu", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                } else {
                                    if (reqStatus == "REJECTED") {
                                        val rejectNote = locationChangeRequest?.get("adminNote")?.toString()
                                        Text(
                                            text = "Yêu cầu gần nhất bị từ chối${if (!rejectNote.isNullOrBlank()) ": $rejectNote" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onOpenLocationChangeRequestClick,
                                        shape = RoundedCornerShape(dimens.radiusM),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_location),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Gửi yêu cầu đổi địa chỉ")
                                    }
                                }
                            }
                        }
                    }

                    StudentTextField(
                        value = landmarkHint,
                        onValueChange = onLandmarkHintChange,
                        label = "Mốc chỉ đường dễ tìm (VD: Đối diện cổng phụ KTX B...)"
                    )
                }

                // SECTION 4: THỜI GIAN HOẠT ĐỘNG & TRẠNG THÁI
                EditSectionCard(title = "Thời gian & Trạng thái bán hàng") {
                    Text(
                        text = "Trạng thái hiện tại",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_LIVE_STATUSES.forEach { (key, label) ->
                            FilterChip(
                                selected = liveStatus.equals(key, ignoreCase = true),
                                onClick = { onLiveStatusSelect(key) },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }

                    Text(
                        text = "Khung giờ bán chính",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_TIME_SLOTS.forEach { slot ->
                            FilterChip(
                                selected = selectedTimeSlots.contains(slot),
                                onClick = { onToggleTimeSlot(slot) },
                                label = { Text(slot, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        TimeSlotBox(
                            label = "Giờ mở cửa",
                            value = openTime,
                            enabled = true,
                            onClick = onOpenTimeClick,
                            modifier = Modifier.weight(1f)
                        )
                        TimeSlotBox(
                            label = "Giờ đóng cửa",
                            value = closeTime,
                            enabled = true,
                            onClick = onCloseTimeClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // SECTION 5: DỊCH VỤ & TIỆN ÍCH
                EditSectionCard(title = "Dịch vụ & Tiện ích") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_AMENITY_OPTIONS.forEach { item ->
                            FilterChip(
                                selected = selectedAmenities.contains(item),
                                onClick = { onToggleAmenity(item) },
                                label = { Text(item, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        FilterChip(
                            selected = capacityValue > 0,
                            onClick = onCapacityClick,
                            label = {
                                Text(
                                    text = if (capacityValue > 0) {
                                        "Sức chứa: $capacityValue người"
                                    } else {
                                        "+ Sức chứa"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Phù hợp đi nhóm đông",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Có bàn rộng cho nhóm bạn, CLB tụ tập",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = groupFriendly, onCheckedChange = onGroupFriendlyChange)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Phù hợp học bài / Deadline",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Không gian yên tĩnh, có wifi & ổ điện",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = studyFriendly, onCheckedChange = onStudyFriendlyChange)
                    }
                }

                // SECTION 6: GIỚI THIỆU QUÁN ĂN (chỉ mô tả ngắn, đồng bộ PlaceDetail)
                EditSectionCard(title = "Giới thiệu quán ăn") {
                    StudentTextField(
                        value = description,
                        onValueChange = onDescriptionChange,
                        label = "Mô tả ngắn nổi bật về không gian, món đặc sản...",
                        singleLine = false,
                        maxLines = 5
                    )
                }

                StudentPrimaryButton(
                    text = if (isLoading) "Đang lưu..." else stringResource(R.string.btn_confirm),
                    isLoading = isLoading,
                    onClick = onSaveClick
                )

                Spacer(modifier = Modifier.height(dimens.spacingXl))
            }
        }
    }
}

@Composable
private fun EditSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun TimeSlotBox(
    label: String,
    value: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Surface(
        onClick = { if (enabled) onClick() },
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = dimens.spacingM, vertical = dimens.spacingS)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BannerManagementDialog(
    banners: List<String>,
    onAddPhotos: () -> Unit,
    onDeleteBanner: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quản lý ảnh bìa (${banners.size}/5)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingM)) {
                if (banners.isEmpty()) {
                    Text(
                        text = "Chưa có ảnh bìa nào. Hãy chọn tối đa 5 ảnh đẹp của quán.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                        itemsIndexed(banners) { idx, uri ->
                            Box(modifier = Modifier.size(width = 120.dp, height = 84.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Banner $idx",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(dimens.radiusM))
                                )
                                Surface(
                                    onClick = { onDeleteBanner(idx) },
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Xóa banner",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (banners.size < 5) {
                    OutlinedButton(
                        onClick = onAddPhotos,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Chọn thêm ảnh từ thư viện")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Xong")
            }
        }
    )
}

@Composable
private fun CapacityInputDialog(
    initialCapacity: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf(if (initialCapacity > 0) initialCapacity.toString() else "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sức chứa quán ăn") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nhập số lượng khách tối đa quán có thể phục vụ cùng lúc.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StudentTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }
                        error = null
                    },
                    label = "Số chỗ ngồi (VD: 40)",
                    errorText = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = input.toIntOrNull()
                    if (v == null || v <= 0) {
                        error = "Vui lòng nhập số lớn hơn 0"
                    } else {
                        onConfirm(v)
                    }
                }
            ) {
                Text("Xác nhận")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun LocationChangeRequestDialog(
    initialAddress: String,
    lat: Double,
    lng: Double,
    onPickOnMap: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (address: String, reason: String) -> Unit
) {
    var newAddress by remember(initialAddress) { mutableStateOf(initialAddress) }
    var reason by remember { mutableStateOf("") }
    var addrError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yêu cầu đổi địa chỉ quán") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onPickOnMap,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_map),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chọn tọa độ mới trên bản đồ")
                }
                Text(
                    text = String.format(Locale.US, "Tọa độ: %.5f, %.5f", lat, lng),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StudentTextField(
                    value = newAddress,
                    onValueChange = {
                        newAddress = it
                        addrError = null
                    },
                    label = "Địa chỉ mới *",
                    errorText = addrError,
                    singleLine = false,
                    maxLines = 3
                )
                StudentTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Lý do thay đổi (VD: Chuyển sang mặt bằng mới...)",
                    singleLine = false,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newAddress.trim().isEmpty()) {
                        addrError = "Vui lòng nhập địa chỉ mới"
                    } else {
                        onSubmit(newAddress.trim(), reason.trim())
                    }
                }
            ) {
                Text("Gửi duyệt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun OwnerEditPlaceScreenPreview() {
    StudentTheme(darkTheme = false) {
        OwnerEditPlaceScreen(
            title = "Cập nhật thông tin quán",
            isCreateMode = false,
            isLoading = false,
            avatarUri = null,
            banners = emptyList(),
            name = "Quán Phở Sinh Viên",
            selectedCategoryName = "Phở & Bún",
            categories = emptyList(),
            selectedPlaceType = Place.PlaceType.RESTAURANT,
            spotType = "FIXED_SHOP",
            phone = "0987654321",
            website = "",
            address = "123 Cầu Giấy, Hà Nội",
            landmarkHint = "Đối diện cổng phụ KTX",
            locationChangeRequest = null,
            openTime = "07:00",
            closeTime = "22:00",
            selectedTimeSlots = setOf("Sáng", "Trưa", "Tối"),
            liveStatus = "SELLING_NOW",
            groupFriendly = true,
            studyFriendly = false,
            selectedAmenities = setOf("Wi-Fi miễn phí", "Chuyển khoản / QR"),
            capacityValue = 40,
            description = "Phở bò truyền thống chuẩn vị sinh viên.",
            onBackClick = {},
            onChangeAvatarClick = {},
            onManageBannerClick = {},
            onNameChange = {},
            onCategorySelect = {},
            onPlaceTypeSelect = {},
            onSpotTypeSelect = {},
            onPhoneChange = {},
            onWebsiteChange = {},
            onAddressChange = {},
            onLandmarkHintChange = {},
            onPickFromMapClick = {},
            onUseCurrentLocationClick = {},
            onOpenLocationChangeRequestClick = {},
            onCancelLocationChangeRequestClick = {},
            onOpenTimeClick = {},
            onCloseTimeClick = {},
            onToggleTimeSlot = {},
            onLiveStatusSelect = {},
            onGroupFriendlyChange = {},
            onStudyFriendlyChange = {},
            onToggleAmenity = {},
            onCapacityClick = {},
            onDescriptionChange = {},
            onSaveClick = {}
        )
    }
}
