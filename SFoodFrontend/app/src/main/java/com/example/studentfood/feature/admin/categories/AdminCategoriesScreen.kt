package com.example.studentfood.feature.admin.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

@Composable
fun AdminCategoriesScreen(
    state: AdminCategoriesState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSave: (AdminCategory?, String, String, Int, Boolean) -> Unit,
    onToggle: (AdminCategory) -> Unit,
    onDelete: (AdminCategory) -> Unit,
    onMoveItem: (Int, Int) -> Unit = { _, _ -> },
    onSaveOrder: () -> Unit = {}
) {
    var editing by remember { mutableStateOf<AdminCategory?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AdminCategory?>(null) }

    val dimens = StudentTheme.dimens
    val activeCount = state.categories.count { it.active }
    val inactiveCount = state.categories.size - activeCount
    val listState = rememberLazyListState()
    val dragDropState = rememberAdminDragDropState(
        lazyListState = listState,
        itemKeys = state.categories.map { it.id },
        enabled = !state.loading && state.categories.size > 1,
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
                    text = "Quản lý danh mục",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Quản lý danh mục món ăn",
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
                    CategoryStats(
                        total = state.categories.size,
                        active = activeCount,
                        inactive = inactiveCount
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimens.spacing3xs)
                    ) {
                        Text(
                            text = "Danh sách danh mục",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nhấn giữ và kéo danh mục để sắp xếp thứ tự hiển thị.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.loading && state.categories.isEmpty()) {
                    items(4) { AdminSkeletonCard() }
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

                    if (!state.loading && state.categories.isEmpty()) {
                        item {
                            AdminEmptyState(
                                title = "Chưa có danh mục nào",
                                subtitle = "Tạo danh mục đầu tiên để phân loại món ăn trên SFood.",
                                icon = Icons.Rounded.Category
                            )
                        }
                    }

                    items(
                        items = state.categories,
                        key = { it.id }
                    ) { category ->
                        CategoryItemCard(
                            modifier = adminDraggableItemModifier(dragDropState, category.id),
                            category = category,
                            onToggle = { onToggle(category) },
                            onEdit = {
                                editing = category
                                showForm = true
                            },
                            onDelete = { deleting = category }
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
                    Text("Thêm danh mục")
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
        CategoryEditorSheet(
            category = editing,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { name, icon, order, active ->
                onSave(editing, name, icon, order, active)
                showForm = false
            }
        )
    }

    deleting?.let { category ->
        AdminConfirmDialog(
            title = "Xóa danh mục?",
            message = "Bạn có chắc chắn muốn xóa danh mục \"${category.name}\"? " +
                    "Nếu danh mục đang được quán sử dụng, hệ thống có thể từ chối xóa.",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = {
                onDelete(category)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun CategoryStats(
    total: Int,
    active: Int,
    inactive: Int
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm)
    ) {
        CategoryStatCard(
            modifier = Modifier.weight(1f),
            title = "Tổng danh mục",
            value = total,
            icon = {
                Icon(
                    Icons.Rounded.Category,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        CategoryStatCard(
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

        CategoryStatCard(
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
private fun CategoryStatCard(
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
private fun CategoryItemCard(
    category: AdminCategory,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val contentAlpha = if (category.active) 1f else 0.42f
    var showActionsDialog by remember { mutableStateOf(false) }

    AdminCard(modifier = modifier, contentPadding = PaddingValues(0.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = dimens.spacingM, end = dimens.spacingXs, top = dimens.spacingS, bottom = dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(dimens.iconContainerL + dimens.spacingM),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(dimens.iconXl),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(Modifier.width(dimens.spacingM))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    Text(
                        category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        buildString {
                            append("Thứ tự #${category.order}")
                            category.icon
                                ?.takeIf { it.isNotBlank() }
                                ?.let { append(" · $it") }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AdminMoreActionsButton(onClick = { showActionsDialog = true })
        }
    }

    if (showActionsDialog) {
        AdminItemActionsDialog(
            title = category.name,
            subtitle = "Danh mục • Thứ tự #${category.order}",
            isActive = category.active,
            toggleLabel = "Hiển thị danh mục",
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
private fun CategoryEditorSheet(
    category: AdminCategory?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Boolean) -> Unit
) {
    var name by remember(category) {
        mutableStateOf(category?.name.orEmpty())
    }

    var icon by remember(category) {
        mutableStateOf(category?.icon.orEmpty())
    }

    var order by remember(category) {
        mutableStateOf(category?.order?.toString() ?: "0")
    }

    var active by remember(category) {
        mutableStateOf(category?.active ?: true)
    }

    var validationError by remember(category) {
        mutableStateOf<String?>(null)
    }

    val dimens = StudentTheme.dimens

    StudentBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimens.spacing3xs)
            ) {
                Text(
                    text = if (category == null) {
                        "Tạo danh mục mới"
                    } else {
                        "Chỉnh sửa danh mục"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Thiết lập thông tin danh mục món ăn trên SFood.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Text(
                text = "Thông tin danh mục",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            StudentTextField(
                value = name,
                onValueChange = {
                    name = it
                    validationError = null
                },
                label = "Tên danh mục",
                errorText = validationError,
                enabled = !saving
            )

            Column {
                StudentTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = "Icon key hoặc URL",
                    enabled = !saving
                )
                Text(
                    text = "Có thể để trống nếu danh mục không sử dụng icon.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = dimens.spacingM, top = dimens.spacing3xs)
                )
            }

            Column {
                StudentTextField(
                    value = order,
                    onValueChange = {
                        order = it.filter(Char::isDigit)
                    },
                    label = "Thứ tự hiển thị",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !saving
                )
                Text(
                    text = "Số nhỏ hơn sẽ được ưu tiên hiển thị trước.",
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
                            text = "Kích hoạt danh mục",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = if (active) {
                                "Danh mục được phép hiển thị."
                            } else {
                                "Danh mục sẽ bị ẩn khỏi ứng dụng."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    StudentSwitch(
                        checked = active,
                        onCheckedChange = { active = it },
                        enabled = !saving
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
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Hủy")
                }

                Button(
                    onClick = {
                        when {
                            name.isBlank() -> {
                                validationError = "Vui lòng nhập tên danh mục."
                            }
                            order.isBlank() -> {
                                validationError = "Vui lòng nhập thứ tự hiển thị."
                            }
                            else -> {
                                onSave(
                                    name.trim(),
                                    icon.trim(),
                                    order.toIntOrNull() ?: 0,
                                    active
                                )
                            }
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        if (saving) "Đang lưu..." else "Lưu danh mục"
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Admin Categories - Light")
@Composable
private fun AdminCategoriesLightPreview() {
    StudentTheme(darkTheme = false) {
        AdminCategoriesScreen(
            state = AdminCategoriesState(
                categories = listOf(
                    AdminCategory("cat1", "Cơm sinh viên", "ic_food_rice", 1, true),
                    AdminCategory("cat2", "Trà sữa & Đồ uống", "ic_food_milk_tea", 2, true),
                    AdminCategory("cat3", "Ăn khuya", null, 3, false)
                )
            ),
            onBack = {},
            onRefresh = {},
            onSave = { _, _, _, _, _ -> },
            onToggle = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Admin Categories - Dark")
@Composable
private fun AdminCategoriesDarkPreview() {
    StudentTheme(darkTheme = true) {
        AdminCategoriesScreen(
            state = AdminCategoriesState(
                categories = listOf(
                    AdminCategory(
                        "cat1",
                        "Cơm sinh viên",
                        "ic_food_rice",
                        1,
                        true
                    )
                )
            ),
            onBack = {},
            onRefresh = {},
            onSave = { _, _, _, _, _ -> },
            onToggle = {},
            onDelete = {}
        )
    }
}
