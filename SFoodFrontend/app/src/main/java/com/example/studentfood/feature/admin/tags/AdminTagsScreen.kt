package com.example.studentfood.feature.admin.tags

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminItemActionsDialog
import com.example.studentfood.feature.admin.common.AdminMoreActionsButton
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.adminDragDropContainer
import com.example.studentfood.feature.admin.common.adminDraggableItemModifier
import com.example.studentfood.feature.admin.common.rememberAdminDragDropState
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject

data class AdminTagItem(
    val tagId: String,
    val code: String?,
    val name: String,
    val groupType: String, // SPACE, FACILITY, VIBE
    val type: String,
    val icon: String?,
    val sortOrder: Int,
    val active: Boolean
)

data class AdminTagsUiState(
    val items: List<AdminTagItem> = emptyList(),
    val searchQuery: String = "",
    val groupFilter: String = "ALL",
    val isLoading: Boolean = true,
    val saving: Boolean = false,
    val isReordering: Boolean = false,
    val hasOrderChanges: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminTagsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminTagsUiState())
    val uiState: StateFlow<AdminTagsUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    init { load() }

    fun onSearchChange(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
        load()
    }

    fun selectGroup(group: String) {
        if (_uiState.value.groupFilter == group) return
        _uiState.update { it.copy(groupFilter = group) }
        load()
    }

    fun load() {
        val st = _uiState.value
        _uiState.update { it.copy(isLoading = it.items.isEmpty(), errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminTags(st.searchQuery.trim().takeIf { it.isNotEmpty() }, st.groupFilter, "ALL")
                .map { list -> list.mapNotNull { mapTag(it) } }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list -> _uiState.update { it.copy(items = list, isLoading = false, errorMessage = null) } },
                    { err -> _uiState.update { it.copy(isLoading = false, errorMessage = "Lỗi tải nhãn: ${err.message}") } }
                )
        )
    }

    fun save(existing: AdminTagItem?, name: String, code: String, groupType: String, sortOrder: Int, active: Boolean) {
        val body = hashMapOf<String, Any>(
            "name" to name.trim(),
            "groupType" to groupType,
            "type" to groupType,
            "sortOrder" to sortOrder,
            "active" to active
        )
        if (code.isNotBlank()) body["code"] = code.trim().uppercase(Locale.ROOT)
        _uiState.update { it.copy(saving = true) }
        val call = if (existing == null) adminRemoteDataSource.createAdminTag(body) else adminRemoteDataSource.updateAdminTag(existing.tagId, body)
        disposables.add(
            call.subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(saving = false, toastMessage = if (existing == null) "Đã tạo nhãn mới" else "Đã cập nhật nhãn") }
                        load()
                    },
                    { err -> _uiState.update { it.copy(saving = false, toastMessage = "Lưu thất bại: ${err.message}") } }
                )
        )
    }

    fun toggle(item: AdminTagItem) {
        disposables.add(
            adminRemoteDataSource.updateAdminTagStatus(item.tagId, !item.active)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { load() },
                    { err -> _uiState.update { it.copy(toastMessage = "Cập nhật thất bại: ${err.message}") } }
                )
        )
    }

    fun delete(item: AdminTagItem) {
        disposables.add(
            adminRemoteDataSource.deleteAdminTag(item.tagId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(toastMessage = "Đã xóa nhãn \"${item.name}\"") }
                        load()
                    },
                    { err -> _uiState.update { it.copy(toastMessage = "Không thể xóa nhãn: ${err.message}") } }
                )
        )
    }

    fun startReorder() {
        val st = _uiState.value
        val needsFullReload = st.searchQuery.isNotBlank() || st.groupFilter != "ALL"
        _uiState.update {
            it.copy(
                searchQuery = "",
                groupFilter = "ALL",
                isReordering = true,
                hasOrderChanges = false
            )
        }
        if (needsFullReload) {
            load()
        }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        _uiState.update { st ->
            if (fromIndex !in st.items.indices || toIndex !in st.items.indices || fromIndex == toIndex) return@update st
            val mutable = st.items.toMutableList()
            val moved = mutable.removeAt(fromIndex)
            mutable.add(toIndex, moved)
            val reindexed = mutable.mapIndexed { idx, item -> item.copy(sortOrder = idx + 1) }
            st.copy(items = reindexed, hasOrderChanges = true)
        }
    }

    fun cancelReorder() {
        val hadChanges = _uiState.value.hasOrderChanges
        _uiState.update { it.copy(isReordering = false, hasOrderChanges = false) }
        if (hadChanges) load()
    }

    fun saveOrder() {
        val ids = _uiState.value.items.map { it.tagId }
        if (ids.isEmpty()) return
        _uiState.update { it.copy(saving = true) }
        disposables.add(
            adminRemoteDataSource.reorderAdminTags(ids)
                .map { list -> list.mapNotNull { mapTag(it) } }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list ->
                        _uiState.update {
                            it.copy(
                                items = if (list.isNotEmpty()) list else it.items,
                                saving = false,
                                isReordering = false,
                                hasOrderChanges = false,
                                toastMessage = "Đã lưu thứ tự nhãn"
                            )
                        }
                    },
                    { err -> _uiState.update { it.copy(saving = false, toastMessage = "Lưu thứ tự thất bại: ${err.message}") } }
                )
        )
    }

    fun consumeToast() { _uiState.update { it.copy(toastMessage = null) } }

    private fun mapTag(m: Map<String, Any?>?): AdminTagItem? {
        if (m == null) return null
        val id = m["tagId"]?.toString()?.takeIf { it.isNotBlank() } ?: return null
        return AdminTagItem(
            tagId = id,
            code = m["code"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            name = m["name"]?.toString().orEmpty(),
            groupType = m["groupType"]?.toString()?.uppercase(Locale.ROOT) ?: "FACILITY",
            type = m["type"]?.toString()?.uppercase(Locale.ROOT) ?: "GENERAL",
            icon = m["icon"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            sortOrder = (m["sortOrder"] as? Number)?.toInt() ?: 0,
            active = (m["isActive"] as? Boolean) ?: true
        )
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

private val TAG_GROUPS = listOf(
    AdminFilterOption("ALL", "Tất cả nhóm"),
    AdminFilterOption("FACILITY", "Tiện ích"),
    AdminFilterOption("SPACE", "Không gian"),
    AdminFilterOption("VIBE", "Phong cách")
)

@Composable
fun AdminTagsScreen(
    viewModel: AdminTagsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var editing by remember { mutableStateOf<AdminTagItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AdminTagItem?>(null) }
    var actionTarget by remember { mutableStateOf<AdminTagItem?>(null) }
    val listState = rememberLazyListState()
    val canDragReorder = state.searchQuery.isBlank() && state.groupFilter == "ALL" && state.items.size > 1
    val dragDropState = rememberAdminDragDropState(
        lazyListState = listState,
        itemKeys = state.items.map { it.tagId },
        enabled = canDragReorder,
        onMove = viewModel::moveItem,
        onDragEnd = { moved -> if (moved) viewModel.saveOrder() },
        onBlockedDrag = {
            if (state.searchQuery.isNotBlank() || state.groupFilter != "ALL") {
                Toast.makeText(context, "Chọn \"Tất cả nhóm\" và xóa tìm kiếm để kéo sắp xếp vị trí", Toast.LENGTH_SHORT).show()
            }
        }
    )

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.takeIf { it.isNotBlank() }?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Quản lý nhãn (Tags)", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text(
                    "${state.items.size} nhãn • Nhấn giữ và kéo để sắp xếp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = viewModel::load) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = MaterialTheme.colorScheme.primary)
            }
        }

        StudentSearchField(
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchChange,
            placeholder = "Tìm tên nhãn, mã code...",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        AdminFilterChipsRow(options = TAG_GROUPS, selected = state.groupFilter, onSelect = viewModel::selectGroup)

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(4) { AdminSkeletonCard() }
                }
                state.items.isEmpty() -> LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    state.errorMessage?.let { item { AdminErrorBanner(it, viewModel::load) } }
                    item {
                        AdminEmptyState(
                            title = "Chưa có nhãn nào",
                            subtitle = "Nhấn nút Thêm nhãn để tạo nhãn tiện ích hoặc không gian quán.",
                            icon = Icons.Rounded.Label,
                            actionLabel = "Tải lại",
                            onAction = viewModel::load
                        )
                    }
                }
                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .adminDragDropContainer(dragDropState),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.items, key = { it.tagId }) { tag ->
                        val contentAlpha = if (tag.active) 1f else 0.42f
                        AdminCard(
                            modifier = adminDraggableItemModifier(dragDropState, tag.tagId),
                            contentPadding = PaddingValues(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).alpha(contentAlpha)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(tag.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                            Text(
                                                text = formatTagGroup(tag.groupType),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        buildString {
                                            append("Thứ tự #${tag.sortOrder}")
                                            tag.code?.let { append(" • Mã: $it") }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AdminMoreActionsButton(onClick = { actionTarget = tag })
                            }
                        }
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { editing = null; showForm = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Thêm nhãn") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }

    actionTarget?.let { item ->
        AdminItemActionsDialog(
            title = item.name,
            subtitle = "${formatTagGroup(item.groupType)} • Thứ tự #${item.sortOrder}",
            isActive = item.active,
            toggleLabel = "Kích hoạt nhãn",
            onToggle = { viewModel.toggle(item) },
            onEdit = { editing = item; showForm = true },
            onDelete = { deleting = item },
            onDismiss = { actionTarget = null }
        )
    }

    if (showForm) {
        TagEditorSheet(
            item = editing,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { name, code, groupType, order, active ->
                viewModel.save(editing, name, code, groupType, order, active)
                showForm = false
            }
        )
    }

    deleting?.let { item ->
        AdminConfirmDialog(
            title = "Xóa nhãn?",
            message = "Xóa nhãn \"${item.name}\" khỏi hệ thống?",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = { viewModel.delete(item); deleting = null },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagEditorSheet(
    item: AdminTagItem?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Boolean) -> Unit
) {
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var code by remember(item) { mutableStateOf(item?.code.orEmpty()) }
    var groupType by remember(item) { mutableStateOf(item?.groupType ?: "FACILITY") }
    var order by remember(item) { mutableStateOf(item?.sortOrder?.toString() ?: "0") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (item == null) "Tạo nhãn mới" else "Chỉnh sửa nhãn",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            StudentTextField(value = name, onValueChange = { name = it; error = null }, label = "Tên nhãn (VD: Wifi mạnh, Có điều hòa)", errorText = error)
            StudentTextField(value = code, onValueChange = { code = it }, label = "Mã code tùy chọn (VD: WIFI, AC)")
            AdminFilterChipsRow(
                options = listOf(
                    AdminFilterOption("FACILITY", "Tiện ích"),
                    AdminFilterOption("SPACE", "Không gian"),
                    AdminFilterOption("VIBE", "Phong cách")
                ),
                selected = groupType,
                onSelect = { groupType = it }
            )
            StudentTextField(
                value = order,
                onValueChange = { order = it.filter(Char::isDigit) },
                label = "Thứ tự hiển thị",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Kích hoạt nhãn", fontWeight = FontWeight.Medium)
                StudentSwitch(checked = active, onCheckedChange = { active = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = {
                        if (name.isBlank()) error = "Vui lòng nhập tên nhãn"
                        else onSave(name, code, groupType, order.toIntOrNull() ?: 0, active)
                    },
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                ) { Text(if (saving) "Đang lưu..." else "Lưu nhãn") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

private fun formatTagGroup(g: String): String = when (g.uppercase(Locale.ROOT)) {
    "SPACE" -> "Không gian"
    "VIBE" -> "Phong cách"
    else -> "Tiện ích"
}
