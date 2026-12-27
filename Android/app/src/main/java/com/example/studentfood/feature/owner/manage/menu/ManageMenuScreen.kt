package com.example.studentfood.feature.owner.manage.menu

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.studentfood.core.common.Resource
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel.ManagePlaceState
import com.example.studentfood.feature.place.place_detail.PlaceDetailViewModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun OwnerMenuTabRoute(
    managePlaceViewModel: ManagePlaceViewModel,
    detailViewModel: PlaceDetailViewModel,
    autoOpenAddSheet: Boolean = false,
    onAutoOpenAddConsumed: () -> Unit = {},
    onGoToManagePlace: () -> Unit
) {
    val stateRes by remember(managePlaceViewModel) { managePlaceViewModel.uiState.asFlow() }
        .collectAsState(initial = managePlaceViewModel.uiState.value)

    LaunchedEffect(Unit) {
        if (stateRes == null || stateRes?.data == null) {
            managePlaceViewModel.loadData()
        }
    }

    val isLoading = stateRes == null || stateRes?.status == Resource.Status.LOADING
    val dataState = stateRes?.data
    val placeId = if (dataState?.type == ManagePlaceState.Type.PLACE) dataState.place?.placeId else null

    when {
        isLoading -> {
            StudentAmbientBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        !placeId.isNullOrBlank() -> {
            ManageMenuRoute(
                viewModel = detailViewModel,
                restaurantId = placeId,
                showBackButton = false,
                autoOpenAddSheet = autoOpenAddSheet,
                onAutoOpenAddConsumed = onAutoOpenAddConsumed,
                onNavigateBack = {}
            )
        }
        else -> {
            StudentAmbientBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_menu),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Chưa có quán ăn để quản lý thực đơn",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hãy hoàn tất thiết lập hoặc liên kết quán ăn ở mục Quán tôi trước khi thêm món ăn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onGoToManagePlace,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Đi tới Quán tôi")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageMenuRoute(
    viewModel: PlaceDetailViewModel,
    restaurantId: String?,
    showBackButton: Boolean = true,
    autoOpenAddSheet: Boolean = false,
    onAutoOpenAddConsumed: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(restaurantId) {
        if (restaurantId.isNullOrBlank()) {
            Toast.makeText(context, R.string.error_missing_place_id, Toast.LENGTH_SHORT).show()
            onNavigateBack()
        } else {
            viewModel.loadMenuItems(restaurantId)
        }
    }

    val menuItemsRaw by remember(viewModel) { viewModel.getMenuItems().asFlow() }
        .collectAsState(initial = emptyList())
    val menuCategories by remember(viewModel) { viewModel.getMenuCategories().asFlow() }
        .collectAsState(initial = emptyList())
    val actionSuccess by remember(viewModel) { viewModel.getActionSuccess().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    LaunchedEffect(actionSuccess) {
        if (actionSuccess == true && !restaurantId.isNullOrBlank()) {
            viewModel.loadMenuItems(restaurantId)
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    var sheetOpen by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }
    var deletingItem by remember { mutableStateOf<MenuItem?>(null) }

    LaunchedEffect(autoOpenAddSheet) {
        if (autoOpenAddSheet) {
            editingItem = null
            sheetOpen = true
            onAutoOpenAddConsumed()
        }
    }

    val items = remember(menuItemsRaw) { menuItemsRaw?.filterNotNull().orEmpty() }

    ManageMenuScreen(
        items = items,
        showBackButton = showBackButton,
        onBackClick = onNavigateBack,
        onAddNewClick = {
            editingItem = null
            sheetOpen = true
        },
        onEditItemClick = { item ->
            editingItem = item
            sheetOpen = true
        },
        onDeleteItemRequest = { item ->
            deletingItem = item
        },
        onToggleAvailability = { item, nextAvailable ->
            viewModel.updateAvailability(item.itemId, nextAvailable)
        }
    )

    if (sheetOpen) {
        AddEditMenuItemSheet(
            itemToEdit = editingItem,
            categories = menuCategories,
            onCreateCategory = { catName, onCreated ->
                viewModel.createMenuCategory(restaurantId, catName, onCreated)
            },
            onDismiss = {
                sheetOpen = false
                editingItem = null
            },
            onSave = { name, price, desc, imageUrl, isAvailable, isSignature, categoryId ->
                val target = editingItem ?: MenuItem().apply {
                    itemId = "ITEM_${System.currentTimeMillis()}"
                    placeId = restaurantId
                }
                target.itemName = name
                target.price = price
                target.description = desc
                target.imageUrl = imageUrl
                target.isAvailable = isAvailable
                target.isSignature = isSignature
                target.menuCategoryId = categoryId

                if (editingItem != null) {
                    viewModel.updateMenuItem(target)
                } else {
                    viewModel.saveMenuItem(target)
                }
                sheetOpen = false
                editingItem = null
            }
        )
    }

    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text(stringResource(R.string.delete_menu_item_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_menu_item_message,
                        item.itemName ?: stringResource(R.string.fallback_menu_item)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingItem = null
                        viewModel.deleteMenuItem(item.itemId)
                    }
                ) {
                    Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageMenuScreen(
    items: List<MenuItem>,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit,
    onAddNewClick: () -> Unit,
    onEditItemClick: (MenuItem) -> Unit,
    onDeleteItemRequest: (MenuItem) -> Unit,
    onToggleAvailability: (MenuItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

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
                            .padding(
                                horizontal = if (showBackButton) 8.dp else dimens.spacingL,
                                vertical = if (showBackButton) 8.dp else 14.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showBackButton) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.title_manage_menu),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = dimens.spacingL,
                    end = dimens.spacingL,
                    top = dimens.spacingM,
                    bottom = if (showBackButton) dimens.spacingM else 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                // Card "Thêm món ăn mới" (khớp fabAdd trong fragment_owner_manage_menu.xml)
                item(key = "add_menu_card") {
                    Card(
                        onClick = onAddNewClick,
                        shape = RoundedCornerShape(dimens.radiusL),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimens.spacingM),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_add),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(dimens.spacingM))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.title_add_menu_item),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.menu_add_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Section Title "Danh mục"
                item(key = "menu_section_title") {
                    Text(
                        text = "Danh mục (${items.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = dimens.spacingS, bottom = dimens.spacingXs)
                    )
                }

                if (items.isEmpty()) {
                    item(key = "menu_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimens.spacing2xl),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_empty),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(96.dp)
                            )
                            Spacer(modifier = Modifier.height(dimens.spacingS))
                            Text(
                                text = "Chưa có món ăn nào trong thực đơn",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = items,
                        key = { it.itemId ?: it.hashCode().toString() }
                    ) { item ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    onDeleteItemRequest(item)
                                }
                                false // Luôn chờ xác nhận Dialog trước khi xóa
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(dimens.radiusM))
                                        .background(MaterialTheme.colorScheme.error)
                                        .padding(horizontal = dimens.spacingL),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_delete),
                                        contentDescription = "Xóa",
                                        tint = MaterialTheme.colorScheme.onError,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        ) {
                            ManageMenuItemCard(
                                item = item,
                                onClick = { onEditItemClick(item) },
                                onLongClick = { onDeleteItemRequest(item) },
                                onEditClick = { onEditItemClick(item) },
                                onToggleAvailability = { next -> onToggleAvailability(item, next) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ManageMenuItemCard(
    item: MenuItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleAvailability: (Boolean) -> Unit
) {
    val dimens = StudentTheme.dimens
    val colors = StudentTheme.colors

    Card(
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_place,
                contentDescription = item.itemName,
                placeholder = painterResource(R.drawable.ic_place),
                error = painterResource(R.drawable.ic_place),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(dimens.radiusM))
            )

            Spacer(modifier = Modifier.width(dimens.spacingM))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.itemName?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.fallback_dish_name),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!item.categoryName.isNullOrBlank() || item.isSignature) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!item.categoryName.isNullOrBlank()) {
                            Text(
                                text = item.categoryName.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (item.isSignature) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "★ Nổi bật",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = item.description?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.fallback_dish_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    Text(
                        text = item.getFormattedPrice(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box(modifier = Modifier.clickable { onToggleAvailability(!item.isAvailable) }) {
                        StudentStatusBadge(
                            text = if (item.isAvailable) {
                                stringResource(R.string.status_selling)
                            } else {
                                stringResource(R.string.status_out_of_stock)
                            },
                            containerColor = if (item.isAvailable) colors.statusOpenContainer else colors.statusClosedContainer,
                            contentColor = if (item.isAvailable) colors.statusOpen else colors.statusClosed
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked = item.isAvailable,
                    onCheckedChange = onToggleAvailability
                )
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = "Chỉnh sửa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditMenuItemSheet(
    itemToEdit: MenuItem?,
    categories: List<Pair<String, String>>,
    onCreateCategory: (name: String, onCreated: (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        price: Double,
        desc: String,
        imageUrl: String,
        isAvailable: Boolean,
        isSignature: Boolean,
        categoryId: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(itemToEdit) { mutableStateOf(itemToEdit?.itemName.orEmpty()) }
    var priceText by remember(itemToEdit) {
        val p = itemToEdit?.price ?: 0.0
        mutableStateOf(if (p > 0) p.toLong().toString() else "")
    }
    var description by remember(itemToEdit) { mutableStateOf(itemToEdit?.description.orEmpty()) }
    var isAvailable by remember(itemToEdit) { mutableStateOf(itemToEdit?.isAvailable ?: true) }
    var isSignature by remember(itemToEdit) { mutableStateOf(itemToEdit?.isSignature ?: false) }
    var selectedCategoryId by remember(itemToEdit) { mutableStateOf(itemToEdit?.menuCategoryId) }
    var imageUriText by remember(itemToEdit) { mutableStateOf(itemToEdit?.imageUrl.orEmpty()) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUriText = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = stringResource(
                    if (itemToEdit != null) R.string.title_edit_menu_item else R.string.title_add_menu_item
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            StudentTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = "Tên món ăn *",
                errorText = nameError
            )

            StudentTextField(
                value = priceText,
                onValueChange = {
                    priceText = it
                    priceError = null
                },
                label = "Giá (VNĐ) *",
                errorText = priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            StudentTextField(
                value = description,
                onValueChange = { description = it },
                label = "Mô tả món ăn",
                singleLine = false,
                maxLines = 4
            )

            // Chọn nhóm món (Category)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nhóm món ăn",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = { showAddCategoryDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("+ Thêm nhóm")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryId.isNullOrBlank(),
                        onClick = { selectedCategoryId = null },
                        label = { Text("Chưa phân loại", style = MaterialTheme.typography.labelMedium) }
                    )
                    categories.forEach { (catId, catName) ->
                        FilterChip(
                            selected = selectedCategoryId == catId,
                            onClick = { selectedCategoryId = catId },
                            label = { Text(catName, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            // Chọn ảnh món ăn
            if (imageUriText.isBlank()) {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(dimens.radiusM),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.menu_item_media_hint))
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
                ) {
                    Box(modifier = Modifier.size(84.dp)) {
                        AsyncImage(
                            model = imageUriText,
                            contentDescription = "Ảnh món ăn",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(dimens.radiusM))
                        )
                        Surface(
                            onClick = { imageUriText = "" },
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
                                    contentDescription = "Xóa ảnh",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Đổi ảnh khác")
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAvailable = !isAvailable }
            ) {
                Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                Text(
                    text = stringResource(R.string.status_selling),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isSignature = !isSignature }
            ) {
                Checkbox(checked = isSignature, onCheckedChange = { isSignature = it })
                Text(
                    text = "Món nổi bật / Đặc trưng của quán (Signature)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(dimens.radiusM),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        if (trimmedName.isEmpty()) {
                            nameError = context.getString(R.string.error_dish_name_required)
                            return@Button
                        }
                        val parsedPrice = parseMoney(priceText)
                        if (parsedPrice == null || parsedPrice <= 0) {
                            priceError = context.getString(R.string.error_price_invalid)
                            return@Button
                        }
                        onSave(
                            trimmedName,
                            parsedPrice,
                            description.trim(),
                            imageUriText,
                            isAvailable,
                            isSignature,
                            selectedCategoryId
                        )
                    },
                    shape = RoundedCornerShape(dimens.radiusM),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Lưu")
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingM))
        }
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Thêm nhóm món mới") },
            text = {
                StudentTextField(
                    value = newCategoryInput,
                    onValueChange = { newCategoryInput = it },
                    label = "Tên nhóm (VD: Món chính, Đồ uống...)"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newCategoryInput.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateCategory(trimmed) { createdId ->
                                selectedCategoryId = createdId
                            }
                            newCategoryInput = ""
                            showAddCategoryDialog = false
                        }
                    }
                ) {
                    Text("Tạo nhóm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

private fun parseMoney(value: String?): Double? {
    val normalized = value
        ?.replace(".", "")
        ?.replace(",", "")
        ?.replace("đ", "")
        ?.trim()
        .orEmpty()
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()
}

@Preview(showBackground = true, name = "ManageMenuScreen - Light")
@Composable
private fun ManageMenuLightPreview() {
    StudentTheme(darkTheme = false) {
        ManageMenuScreen(
            items = listOf(
                MenuItem().apply {
                    itemId = "1"
                    itemName = "Cơm sườn bì chả"
                    description = "Sườn nướng mật ong, bì thính, chả trứng hấp nóng hổi"
                    price = 38000.0
                    isAvailable = true
                },
                MenuItem().apply {
                    itemId = "2"
                    itemName = "Trà đào cam sả"
                    description = "Ly lớn mát lạnh giải nhiệt"
                    price = 22000.0
                    isAvailable = false
                }
            ),
            onBackClick = {},
            onAddNewClick = {},
            onEditItemClick = {},
            onDeleteItemRequest = {},
            onToggleAvailability = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "ManageMenuScreen - Dark")
@Composable
private fun ManageMenuDarkPreview() {
    StudentTheme(darkTheme = true) {
        ManageMenuScreen(
            items = emptyList(),
            onBackClick = {},
            onAddNewClick = {},
            onEditItemClick = {},
            onDeleteItemRequest = {},
            onToggleAvailability = { _, _ -> }
        )
    }
}
