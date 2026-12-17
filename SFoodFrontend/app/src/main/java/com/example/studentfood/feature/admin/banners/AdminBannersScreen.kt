package com.example.studentfood.feature.admin.banners

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminItemActionsDialog
import com.example.studentfood.feature.admin.common.AdminMoreActionsButton
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.adminDragDropContainer
import com.example.studentfood.feature.admin.common.adminDraggableItemModifier
import com.example.studentfood.feature.admin.common.rememberAdminDragDropState
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun AdminBannersScreen(
    state: AdminBannersState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSave: (AdminBanner?, String, String, String, String, Int, Boolean, String, String) -> Unit,
    onUploadImage: (Uri, (String) -> Unit) -> Unit,
    onToggle: (AdminBanner) -> Unit,
    onDelete: (AdminBanner) -> Unit,
    onMoveItem: (Int, Int) -> Unit = { _, _ -> },
    onSaveOrder: () -> Unit = {}
) {
    var editing by remember { mutableStateOf<AdminBanner?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AdminBanner?>(null) }

    val dimens = StudentTheme.dimens
    val activeCount = state.banners.count { it.isActive }
    val inactiveCount = state.banners.size - activeCount
    val listState = rememberLazyListState()
    val dragDropState = rememberAdminDragDropState(
        lazyListState = listState,
        itemKeys = state.banners.map { it.id },
        enabled = !state.loading && state.banners.size > 1,
        onMove = onMoveItem,
        onDragEnd = { moved -> if (moved) onSaveOrder() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimens.spacingM,
                    end = dimens.spacingS,
                    top = dimens.spacingM,
                    bottom = dimens.spacingXs
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quản lý banner",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Quản lý nội dung trang chủ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onRefresh,
                enabled = !state.loading
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Làm mới",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .adminDragDropContainer(dragDropState),
                contentPadding = PaddingValues(start = dimens.spacingL, end = dimens.spacingL, top = dimens.spacingL, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                item {
                    BannerStats(
                        total = state.banners.size,
                        active = activeCount,
                        inactive = inactiveCount
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimens.spacing3xs)
                    ) {
                        Text(
                            text = "Danh sách banner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nhấn giữ và kéo banner để sắp xếp thứ tự hiển thị.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.loading && state.banners.isEmpty()) {
                    items(3) { AdminSkeletonCard() }
                } else {
                    state.error?.let { error ->
                        item {
                            AdminErrorBanner(
                                message = error,
                                onRetry = onRefresh
                            )
                        }
                    }

                    state.message?.let { message ->
                        item {
                            SuccessMessageCard(message = message)
                        }
                    }

                    if (!state.loading && state.banners.isEmpty()) {
                        item {
                            AdminEmptyState(
                                title = "Chưa có banner nào",
                                subtitle = "Tạo banner đầu tiên để hiển thị chương trình ưu đãi trên trang chủ.",
                                icon = Icons.Rounded.Slideshow
                            )
                        }
                    }

                    items(
                        items = state.banners,
                        key = { it.id }
                    ) { banner ->
                        BannerItemCard(
                            modifier = adminDraggableItemModifier(dragDropState, banner.id),
                            banner = banner,
                            onToggle = { onToggle(banner) },
                            onEdit = {
                                editing = banner
                                showForm = true
                            },
                            onDelete = { deleting = banner }
                        )
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = {
                    editing = null
                    showForm = true
                },
                icon = {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                },
                text = {
                    Text("Thêm banner")
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(dimens.spacingL)
            )
        }
    }

    if (showForm) {
        BannerEditorSheet(
            banner = editing,
            saving = state.saving,
            onUploadImage = onUploadImage,
            onDismiss = { showForm = false },
            onSave = { title, url, action, target, order, active, start, end ->
                onSave(
                    editing,
                    title,
                    url,
                    action,
                    target,
                    order,
                    active,
                    start,
                    end
                )
                showForm = false
            }
        )
    }

    deleting?.let { banner ->
        AdminConfirmDialog(
            title = "Xóa banner?",
            message = "Bạn có chắc chắn muốn xóa banner \"${banner.title}\"? " +
                    "Hành động này không thể hoàn tác.",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = {
                onDelete(banner)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun BannerStats(
    total: Int,
    active: Int,
    inactive: Int
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm)
    ) {
        BannerStatCard(
            modifier = Modifier.weight(1f),
            title = "Tổng banner",
            value = total,
            icon = {
                Icon(
                    Icons.Rounded.Slideshow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        BannerStatCard(
            modifier = Modifier.weight(1f),
            title = "Đang bật",
            value = active,
            icon = {
                Icon(
                    Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        BannerStatCard(
            modifier = Modifier.weight(1f),
            title = "Đã tắt",
            value = inactive,
            icon = {
                Icon(
                    Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
    }
}

@Composable
private fun BannerStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: Int,
    icon: @Composable () -> Unit
) {
    val dimens = StudentTheme.dimens
    AdminCard(modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            icon()

            Text(
                value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun resolveBannerImageModel(imageUrl: String): Any {
    val context = androidx.compose.ui.platform.LocalContext.current
    val trimmed = imageUrl.trim()
    if (trimmed.isNotEmpty()
        && !trimmed.startsWith("http://", true)
        && !trimmed.startsWith("https://", true)
        && !trimmed.startsWith("content://", true)
        && !trimmed.startsWith("file://", true)
        && !trimmed.startsWith("/")
    ) {
        val resId = remember(trimmed) {
            context.resources.getIdentifier(trimmed, "drawable", context.packageName)
        }
        if (resId != 0) return resId
    }
    return trimmed
}

@Composable
private fun BannerItemCard(
    banner: AdminBanner,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val imageModel = resolveBannerImageModel(banner.imageUrl)
    val contentAlpha = if (banner.isActive) 1f else 0.42f
    var showActionsDialog by remember { mutableStateOf(false) }

    AdminCard(modifier = modifier, contentPadding = PaddingValues(0.dp)) {
        Column {
            Box(modifier = Modifier.alpha(contentAlpha)) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = banner.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(dimens.spacingSm),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f)
                ) {
                    Text(
                        "Thứ tự #${banner.sortOrder}",
                        modifier = Modifier.padding(
                            horizontal = dimens.spacingSm,
                            vertical = dimens.spacing3xs
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dimens.spacingM, end = dimens.spacingXs, top = dimens.spacingS, bottom = dimens.spacingS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    Text(
                        banner.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        "Điều hướng: ${banner.actionType?.takeIf { it.isNotBlank() } ?: "Không có"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AdminMoreActionsButton(onClick = { showActionsDialog = true })
            }
        }
    }

    if (showActionsDialog) {
        AdminItemActionsDialog(
            title = banner.title,
            subtitle = "Banner • Thứ tự #${banner.sortOrder}",
            isActive = banner.isActive,
            toggleLabel = "Hiển thị banner",
            onToggle = onToggle,
            onEdit = onEdit,
            onDelete = onDelete,
            onDismiss = { showActionsDialog = false }
        )
    }
}

@Composable
private fun SuccessMessageCard(
    message: String
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            message,
            modifier = Modifier.padding(dimens.spacingM),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerEditorSheet(
    banner: AdminBanner?,
    saving: Boolean,
    onUploadImage: (Uri, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, Boolean, String, String) -> Unit
) {
    var title by remember(banner) {
        mutableStateOf(banner?.title.orEmpty())
    }
    var url by remember(banner) {
        mutableStateOf(banner?.imageUrl.orEmpty())
    }
    var action by remember(banner) {
        mutableStateOf(banner?.actionType.orEmpty())
    }
    var target by remember(banner) {
        mutableStateOf(banner?.actionTarget.orEmpty())
    }
    var order by remember(banner) {
        mutableStateOf(banner?.sortOrder?.toString() ?: "0")
    }
    var active by remember(banner) {
        mutableStateOf(banner?.isActive ?: true)
    }
    var start by remember(banner) {
        mutableStateOf(banner?.startDate.orEmpty())
    }
    var end by remember(banner) {
        mutableStateOf(banner?.endDate.orEmpty())
    }
    var validationError by remember(banner) {
        mutableStateOf<String?>(null)
    }
    var uploading by remember {
        mutableStateOf(false)
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            uploading = true
            onUploadImage(uri) { uploadedUrl ->
                url = uploadedUrl
                uploading = false
            }
        }
    }

    val dimens = StudentTheme.dimens

    StudentBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimens.spacing3xs)
            ) {
                Text(
                    text = if (banner == null) "Tạo banner mới" else "Chỉnh sửa banner",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Thiết lập nội dung hiển thị trên trang chủ SFood.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Text(
                text = "Hình ảnh banner",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (url.isNotBlank()) {
                AsyncImage(
                    model = resolveBannerImageModel(url),
                    contentDescription = "Xem trước banner",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        Icon(
                            Icons.Rounded.Image,
                            contentDescription = null,
                            modifier = Modifier.size(dimens.icon2xl),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Chưa chọn hình ảnh",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    imagePicker.launch("image/*")
                },
                enabled = !saving && !uploading,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    Icons.Rounded.Image,
                    contentDescription = null
                )
                Spacer(Modifier.width(dimens.spacingS))
                Text(
                    when {
                        uploading -> "Đang tải ảnh lên..."
                        url.isNotBlank() -> "Thay đổi hình ảnh"
                        else -> "Chọn ảnh từ thiết bị"
                    }
                )
            }

            if (uploading || saving) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider()

            Text(
                text = "Thông tin cơ bản",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            StudentTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationError = null
                },
                label = "Tiêu đề banner",
                errorText = validationError,
                enabled = !saving && !uploading
            )

            Column {
                StudentTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = "URL ảnh Cloudinary",
                    enabled = !saving && !uploading
                )
                Text(
                    text = "Tự động điền sau khi tải ảnh lên.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = dimens.spacingM, top = dimens.spacing3xs)
                )
            }

            HorizontalDivider()

            Text(
                text = "Điều hướng khi nhấn banner",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column {
                StudentTextField(
                    value = action,
                    onValueChange = { action = it },
                    label = "Loại điều hướng",
                    enabled = !saving && !uploading
                )
                Text(
                    text = "Ví dụ: PROMOTION. Để trống nếu banner không có điều hướng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = dimens.spacingM, top = dimens.spacing3xs)
                )
            }

            StudentTextField(
                value = target,
                onValueChange = { target = it },
                label = "Đích điều hướng",
                enabled = !saving && !uploading
            )

            HorizontalDivider()

            Text(
                text = "Lịch hiển thị",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            StudentTextField(
                value = order,
                onValueChange = {
                    order = it.filter(Char::isDigit)
                },
                label = "Thứ tự hiển thị",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = !saving && !uploading
            )

            Column {
                StudentTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = "Thời gian bắt đầu",
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null
                        )
                    },
                    enabled = !saving && !uploading
                )
                Text(
                    text = "ISO-8601, ví dụ 2026-12-13T08:00:00. Để trống nếu không giới hạn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = dimens.spacingM, top = dimens.spacing3xs)
                )
            }

            Column {
                StudentTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = "Thời gian kết thúc",
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null
                        )
                    },
                    enabled = !saving && !uploading
                )
                Text(
                    text = "ISO-8601, ví dụ 2026-12-31T23:59:59. Để trống nếu không giới hạn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = dimens.spacingM, top = dimens.spacing3xs)
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacing3xs)
                    ) {
                        Text(
                            text = "Kích hoạt banner",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (active) {
                                "Banner sẽ được phép hiển thị."
                            } else {
                                "Banner sẽ bị ẩn khỏi trang chủ."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StudentSwitch(
                        checked = active,
                        onCheckedChange = { active = it },
                        enabled = !saving && !uploading
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !saving && !uploading,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Hủy")
                }

                Button(
                    onClick = {
                        when {
                            title.isBlank() -> {
                                validationError = "Vui lòng nhập tiêu đề banner."
                            }
                            url.isBlank() -> {
                                validationError = "Vui lòng chọn hình ảnh banner."
                            }
                            uploading -> {
                                validationError = "Vui lòng đợi ảnh tải lên hoàn tất."
                            }
                            else -> {
                                onSave(
                                    title.trim(),
                                    url.trim(),
                                    action.trim(),
                                    target.trim(),
                                    order.toIntOrNull() ?: 0,
                                    active,
                                    start.trim(),
                                    end.trim()
                                )
                            }
                        }
                    },
                    enabled = !saving && !uploading,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        if (saving) "Đang lưu..." else "Lưu banner"
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Admin banners - Light")
@Composable
private fun AdminBannersLightPreview() {
    StudentTheme(darkTheme = false) {
        AdminBannersScreen(
            state = AdminBannersState(
                banners = listOf(
                    AdminBanner(
                        "preview-1",
                        "Ưu đãi đặc biệt dành cho sinh viên",
                        "",
                        "PROMOTION",
                        "",
                        1,
                        true,
                        null,
                        null
                    ),
                    AdminBanner(
                        "preview-2",
                        "Khám phá những quán ăn ngon",
                        "",
                        null,
                        null,
                        2,
                        false,
                        null,
                        null
                    )
                )
            ),
            onBack = {},
            onRefresh = {},
            onSave = { _, _, _, _, _, _, _, _, _ -> },
            onUploadImage = { _, _ -> },
            onToggle = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Admin banners - Dark")
@Composable
private fun AdminBannersDarkPreview() {
    StudentTheme(darkTheme = true) {
        AdminBannersScreen(
            state = AdminBannersState(
                banners = listOf(
                    AdminBanner(
                        "preview-1",
                        "Ưu đãi đặc biệt dành cho sinh viên",
                        "",
                        "PROMOTION",
                        "",
                        1,
                        true,
                        null,
                        null
                    )
                )
            ),
            onBack = {},
            onRefresh = {},
            onSave = { _, _, _, _, _, _, _, _, _ -> },
            onUploadImage = { _, _ -> },
            onToggle = {},
            onDelete = {}
        )
    }
}
