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
import androidx.compose.material.icons.rounded.PlayCircle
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
import androidx.compose.ui.draw.alpha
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
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.place_detail.suggest.PickedLocationResult
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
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

private val OWNER_SCHEDULE_PRESETS = listOf(
    "Cả tuần (T2 - CN)",
    "Thứ 2 - Thứ 6",
    "Thứ 2 - Thứ 7",
    "Mở cửa 24/7"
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
    val descImagesRaw by remember(viewModel) { viewModel.getDescriptionImages().asFlow() }
        .collectAsState(initial = emptyList())
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val saveSuccess by remember(viewModel) { viewModel.getSaveSuccess().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    val currentLocationFix by remember(locationViewModel) {
        locationViewModel.getCurrentLocationFix().asFlow()
    }.collectAsState(initial = null)

    // Form state
    var initializedForId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var selectedCategoryName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var openTime by remember { mutableStateOf("08:00") }
    var closeTime by remember { mutableStateOf("22:00") }
    var scheduleType by remember { mutableStateOf("Cả tuần (T2 - CN)") }
    var customScheduleText by remember { mutableStateOf("") }
    var selectedAmenities by remember { mutableStateOf<Set<String>>(emptySet()) }
    var capacityValue by remember { mutableIntStateOf(0) }
    var waitingForGps by remember { mutableStateOf(false) }

    // Dialog states
    var showBannerDialog by remember { mutableStateOf(false) }
    var showCapacityDialog by remember { mutableStateOf(false) }
    var showCustomScheduleDialog by remember { mutableStateOf(false) }

    val categories = remember(categoriesRaw) { categoriesRaw?.filterNotNull().orEmpty() }
    val bannerList = remember(bannersRaw) { bannersRaw?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty() }
    val descImages = remember(descImagesRaw) { descImagesRaw?.filterNotNull().orEmpty() }

    LaunchedEffect(placeId, isCreateMode) {
        viewModel.loadPlace(placeId, isCreateMode)
    }

    // Điền dữ liệu lần đầu khi Place được tải xong
    LaunchedEffect(place?.placeId) {
        val p = place ?: return@LaunchedEffect
        val key = p.placeId ?: "new"
        if (initializedForId == key) return@LaunchedEffect
        initializedForId = key

        name = p.name.orEmpty()
        description = p.description.orEmpty()
        phone = p.phone.orEmpty()
        website = p.website.orEmpty()
        address = p.address.orEmpty()
        selectedCategoryName = p.cuisine.orEmpty()

        val hours = p.openingHours?.takeIf { it.contains("-") } ?: "08:00 - 22:00"
        val parts = hours.split("-")
        if (parts.size == 2) {
            openTime = parts[0].trim()
            closeTime = parts[1].trim()
        }

        val note = p.statusNote?.trim().orEmpty()
        if (note.isNotEmpty()) {
            scheduleType = note
            if (note !in OWNER_SCHEDULE_PRESETS) {
                customScheduleText = note
            }
        }

        val amenSet = mutableSetOf<String>()
        var parsedCapacity = 0
        p.amenities?.filterNotNull()?.forEach { raw ->
            if (raw.startsWith("Sức chứa:", ignoreCase = true)) {
                val digits = raw.filter { it.isDigit() }
                parsedCapacity = digits.toIntOrNull() ?: 0
            } else {
                amenSet.add(raw)
            }
        }
        selectedAmenities = amenSet
        capacityValue = parsedCapacity
    }

    // Nhận vị trí trả về từ LocationPickerRoute
    LaunchedEffect(pickedLocation) {
        val loc = pickedLocation ?: return@LaunchedEffect
        viewModel.updateLocation(loc.latitude, loc.longitude, loc.address)
        if (!loc.address.isNullOrBlank()) {
            address = loc.address
        }
        onPickedLocationConsumed()
    }

    // Nhận tọa độ GPS trực tiếp khi người dùng nhấn lấy vị trí hiện tại
    LaunchedEffect(currentLocationFix) {
        val fix = currentLocationFix ?: return@LaunchedEffect
        if (!waitingForGps) return@LaunchedEffect
        waitingForGps = false
        geocodingHelper.getAddress(LatLng(fix.latitude, fix.longitude)) { resolved ->
            if (!resolved.isNullOrBlank()) {
                address = resolved
                viewModel.updateLocation(fix.latitude, fix.longitude, resolved)
            }
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess == true) {
            Toast.makeText(
                context,
                if (isCreateMode) "Đã tạo địa điểm thành công" else "Đã cập nhật thông tin thành công",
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

    // Media Pickers (Photo Picker API)
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) viewModel.setAvatarUri(uri.toString())
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addBanners(uris.mapTo(ArrayList<String?>()) { it.toString() })
        }
    }

    val descMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addDescriptionMedia(ArrayList(uris), context.contentResolver)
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
            Toast.makeText(context, "Cần quyền vị trí để lấy địa chỉ hiện tại", Toast.LENGTH_SHORT).show()
        }
    }

    fun pickTime(isOpen: Boolean) {
        val current = if (isOpen) openTime else closeTime
        val parts = current.split(":")
        val initH = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: if (isOpen) 8 else 22
        val initM = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, h, m ->
                val formatted = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                if (isOpen) openTime = formatted else closeTime = formatted
            },
            initH,
            initM,
            true
        ).show()
    }

    OwnerEditPlaceScreen(
        title = if (isCreateMode) "Thêm địa điểm mới" else "Chỉnh sửa thông tin",
        isLoading = isLoading == true,
        avatarUri = avatarUri,
        banners = bannerList,
        name = name,
        selectedCategoryName = selectedCategoryName,
        categories = categories,
        phone = phone,
        website = website,
        address = address,
        scheduleType = scheduleType,
        customScheduleText = customScheduleText,
        openTime = openTime,
        closeTime = closeTime,
        selectedAmenities = selectedAmenities,
        capacityValue = capacityValue,
        description = description,
        descriptionImages = descImages,
        onBackClick = onNavigateBack,
        onChangeAvatarClick = {
            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onManageBannerClick = { showBannerDialog = true },
        onNameChange = { name = it },
        onCategorySelect = { cat -> selectedCategoryName = cat.categoryName.orEmpty() },
        onPhoneChange = { phone = it },
        onWebsiteChange = { website = it },
        onAddressChange = { address = it },
        onPickFromMapClick = {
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
        onScheduleSelect = { preset ->
            scheduleType = preset
            if (preset == "Mở cửa 24/7") {
                openTime = "00:00"
                closeTime = "23:59"
            }
        },
        onCustomScheduleClick = { showCustomScheduleDialog = true },
        onOpenTimeClick = { pickTime(true) },
        onCloseTimeClick = { pickTime(false) },
        onToggleAmenity = { item ->
            selectedAmenities = if (selectedAmenities.contains(item)) {
                selectedAmenities - item
            } else {
                selectedAmenities + item
            }
        },
        onCapacityClick = { showCapacityDialog = true },
        onDescriptionChange = { description = it },
        onAddDescriptionMediaClick = {
            descMediaPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
            )
        },
        onRemoveDescriptionMedia = { idx -> viewModel.removeDescriptionMedia(idx) },
        onSaveClick = {
            val matchedCat = categories.firstOrNull {
                it.categoryName.equals(selectedCategoryName, ignoreCase = true)
            }
            val finalAmenities = selectedAmenities.mapTo(ArrayList<String?>()) { it }
            viewModel.savePlace(
                name.trim(),
                description.trim(),
                phone.trim(),
                website.trim(),
                address.trim(),
                matchedCat,
                "$openTime - $closeTime",
                scheduleType,
                finalAmenities,
                capacityValue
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

    if (showCustomScheduleDialog) {
        CustomScheduleDialog(
            initialText = customScheduleText,
            onDismiss = { showCustomScheduleDialog = false },
            onConfirm = { newText ->
                customScheduleText = newText
                scheduleType = newText
                showCustomScheduleDialog = false
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun OwnerEditPlaceScreen(
    title: String,
    isLoading: Boolean,
    avatarUri: String?,
    banners: List<String>,
    name: String,
    selectedCategoryName: String,
    categories: List<Category>,
    phone: String,
    website: String,
    address: String,
    scheduleType: String,
    customScheduleText: String,
    openTime: String,
    closeTime: String,
    selectedAmenities: Set<String>,
    capacityValue: Int,
    description: String,
    descriptionImages: List<Image>,
    onBackClick: () -> Unit,
    onChangeAvatarClick: () -> Unit,
    onManageBannerClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onPhoneChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onPickFromMapClick: () -> Unit,
    onUseCurrentLocationClick: () -> Unit,
    onScheduleSelect: (String) -> Unit,
    onCustomScheduleClick: () -> Unit,
    onOpenTimeClick: () -> Unit,
    onCloseTimeClick: () -> Unit,
    onToggleAmenity: (String) -> Unit,
    onCapacityClick: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddDescriptionMediaClick: () -> Unit,
    onRemoveDescriptionMedia: (Int) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var categoryDropdownOpen by remember { mutableStateOf(false) }
    val is247 = scheduleType == "Mở cửa 24/7"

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
                // SECTION 1: HÌNH ẢNH (BANNER + AVATAR)
                EditSectionCard(title = "Hình ảnh cửa hàng") {
                    // Banner Gallery Preview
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

                    // Avatar row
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

                // SECTION 2: THÔNG TIN CƠ BẢN
                EditSectionCard(title = "Thông tin cơ bản") {
                    StudentTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = "Tên nhà hàng / quán ăn *"
                    )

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

                // SECTION 3: LIÊN HỆ & VỊ TRÍ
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
                            Text("Chọn trên bản đồ", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                }

                // SECTION 4: GIỜ HOẠT ĐỘNG
                EditSectionCard(title = "Thời gian hoạt động") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OWNER_SCHEDULE_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = scheduleType == preset,
                                onClick = { onScheduleSelect(preset) },
                                label = { Text(preset, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        val isCustomSelected = scheduleType !in OWNER_SCHEDULE_PRESETS
                        FilterChip(
                            selected = isCustomSelected,
                            onClick = onCustomScheduleClick,
                            label = {
                                Text(
                                    text = if (isCustomSelected && customScheduleText.isNotBlank()) {
                                        customScheduleText
                                    } else {
                                        "Tùy chỉnh khác"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (is247) 0.5f else 1f),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        TimeSlotBox(
                            label = "Giờ mở cửa",
                            value = openTime,
                            enabled = !is247,
                            onClick = onOpenTimeClick,
                            modifier = Modifier.weight(1f)
                        )
                        TimeSlotBox(
                            label = "Giờ đóng cửa",
                            value = closeTime,
                            enabled = !is247,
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
                }

                // SECTION 6: GIỚI THIỆU & ẢNH/VIDEO MÔ TẢ
                EditSectionCard(title = "Giới thiệu quán ăn") {
                    StudentTextField(
                        value = description,
                        onValueChange = onDescriptionChange,
                        label = "Mô tả nổi bật về không gian, món đặc sản...",
                        singleLine = false,
                        maxLines = 5
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ảnh / Video giới thiệu (${descriptionImages.size}/6)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onAddDescriptionMediaClick,
                            shape = RoundedCornerShape(dimens.radiusM),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Thêm media", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (descriptionImages.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(descriptionImages) { idx, img ->
                                val model = img.url?.takeIf { it.isNotBlank() } ?: img.getImageValue()
                                Box(modifier = Modifier.size(84.dp)) {
                                    AsyncImage(
                                        model = model,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(dimens.radiusM))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                    if (img.type == Image.ImageType.VIDEO) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .align(Alignment.Center)
                                        )
                                    }
                                    Surface(
                                        onClick = { onRemoveDescriptionMedia(idx) },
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
                                                contentDescription = "Xóa",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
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
        title = { Text("Sức chứa của quán") },
        text = {
            StudentTextField(
                value = input,
                onValueChange = {
                    input = it
                    error = null
                },
                label = "Số chỗ ngồi (người)",
                errorText = error,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val value = input.trim().toIntOrNull()
                    if (value == null || value < 0) {
                        error = "Vui lòng nhập số hợp lệ"
                    } else {
                        onConfirm(value)
                    }
                }
            ) {
                Text("Lưu")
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
private fun CustomScheduleDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var input by remember { mutableStateOf(initialText) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lịch hoạt động tùy chỉnh") },
        text = {
            StudentTextField(
                value = input,
                onValueChange = {
                    input = it
                    error = null
                },
                label = "VD: Nghỉ Chủ nhật hàng tuần",
                errorText = error
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = input.trim()
                    if (trimmed.isEmpty()) {
                        error = "Vui lòng nhập thông tin"
                    } else {
                        onConfirm(trimmed)
                    }
                }
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Preview(showBackground = true, name = "OwnerEditPlaceScreen - Light")
@Composable
private fun OwnerEditPlaceLightPreview() {
    StudentTheme(darkTheme = false) {
        OwnerEditPlaceScreen(
            title = "Chỉnh sửa thông tin",
            isLoading = false,
            avatarUri = null,
            banners = emptyList(),
            name = "Bún Chả Sinh Viên",
            selectedCategoryName = "Cơm & Bún",
            categories = emptyList(),
            phone = "0988123456",
            website = "",
            address = "102 Xuân Thủy, Cầu Giấy",
            scheduleType = "Cả tuần (T2 - CN)",
            customScheduleText = "",
            openTime = "08:00",
            closeTime = "22:00",
            selectedAmenities = setOf("Wi-Fi miễn phí", "Tiền mặt"),
            capacityValue = 40,
            description = "Quán ăn sạch sẽ, giá sinh viên.",
            descriptionImages = emptyList(),
            onBackClick = {},
            onChangeAvatarClick = {},
            onManageBannerClick = {},
            onNameChange = {},
            onCategorySelect = {},
            onPhoneChange = {},
            onWebsiteChange = {},
            onAddressChange = {},
            onPickFromMapClick = {},
            onUseCurrentLocationClick = {},
            onScheduleSelect = {},
            onCustomScheduleClick = {},
            onOpenTimeClick = {},
            onCloseTimeClick = {},
            onToggleAmenity = {},
            onCapacityClick = {},
            onDescriptionChange = {},
            onAddDescriptionMediaClick = {},
            onRemoveDescriptionMedia = {},
            onSaveClick = {}
        )
    }
}

@Preview(showBackground = true, name = "OwnerEditPlaceScreen - Dark")
@Composable
private fun OwnerEditPlaceDarkPreview() {
    StudentTheme(darkTheme = true) {
        OwnerEditPlaceScreen(
            title = "Thêm địa điểm mới",
            isLoading = false,
            avatarUri = null,
            banners = emptyList(),
            name = "",
            selectedCategoryName = "",
            categories = emptyList(),
            phone = "",
            website = "",
            address = "",
            scheduleType = "Mở cửa 24/7",
            customScheduleText = "",
            openTime = "00:00",
            closeTime = "23:59",
            selectedAmenities = emptySet(),
            capacityValue = 0,
            description = "",
            descriptionImages = emptyList(),
            onBackClick = {},
            onChangeAvatarClick = {},
            onManageBannerClick = {},
            onNameChange = {},
            onCategorySelect = {},
            onPhoneChange = {},
            onWebsiteChange = {},
            onAddressChange = {},
            onPickFromMapClick = {},
            onUseCurrentLocationClick = {},
            onScheduleSelect = {},
            onCustomScheduleClick = {},
            onOpenTimeClick = {},
            onCloseTimeClick = {},
            onToggleAmenity = {},
            onCapacityClick = {},
            onDescriptionChange = {},
            onAddDescriptionMediaClick = {},
            onRemoveDescriptionMedia = {},
            onSaveClick = {}
        )
    }
}
