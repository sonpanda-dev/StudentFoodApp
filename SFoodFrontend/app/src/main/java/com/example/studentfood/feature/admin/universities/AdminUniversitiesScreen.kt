package com.example.studentfood.feature.admin.universities

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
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
import javax.inject.Inject

data class AdminUniversityItem(
    val id: String,
    val name: String,
    val shortName: String,
    val province: String?,
    val address: String?,
    val website: String?,
    val latitude: Double?,
    val longitude: Double?,
    val sortOrder: Int = 0,
    val active: Boolean
)

data class AdminUniversitiesUiState(
    val items: List<AdminUniversityItem> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "ALL",
    val isLoading: Boolean = true,
    val saving: Boolean = false,
    val isReordering: Boolean = false,
    val hasOrderChanges: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminUniversitiesViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUniversitiesUiState())
    val uiState: StateFlow<AdminUniversitiesUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    init { load() }

    fun onSearchChange(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
        load()
    }

    fun selectStatus(s: String) {
        if (_uiState.value.statusFilter == s) return
        _uiState.update { it.copy(statusFilter = s) }
        load()
    }

    fun load() {
        val st = _uiState.value
        _uiState.update { it.copy(isLoading = it.items.isEmpty(), errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminUniversities(st.searchQuery.trim().takeIf { it.isNotEmpty() }, st.statusFilter)
                .map { list -> list.mapNotNull { mapUni(it) } }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list -> _uiState.update { it.copy(items = list, isLoading = false, errorMessage = null) } },
                    { err -> _uiState.update { it.copy(isLoading = false, errorMessage = "Lỗi tải trường ĐH: ${err.message}") } }
                )
        )
    }

    fun save(
        existing: AdminUniversityItem?,
        name: String,
        shortName: String,
        province: String,
        address: String,
        lat: String,
        lng: String,
        active: Boolean
    ) {
        val body = hashMapOf<String, Any>(
            "name" to name.trim(),
            "shortName" to shortName.trim(),
            "province" to province.trim(),
            "address" to address.trim(),
            "active" to active
        )
        lat.trim().toDoubleOrNull()?.let { body["latitude"] = it }
        lng.trim().toDoubleOrNull()?.let { body["longitude"] = it }

        _uiState.update { it.copy(saving = true) }
        val call = if (existing == null) {
            adminRemoteDataSource.createAdminUniversity(body)
        } else {
            adminRemoteDataSource.updateAdminUniversity(existing.id, body)
        }
        disposables.add(
            call.subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update {
                            it.copy(
                                saving = false,
                                toastMessage = if (existing == null) "Đã thêm trường đại học" else "Đã cập nhật trường đại học"
                            )
                        }
                        load()
                    },
                    { err -> _uiState.update { it.copy(saving = false, toastMessage = "Lưu thất bại: ${err.message}") } }
                )
        )
    }

    fun toggle(item: AdminUniversityItem) {
        disposables.add(
            adminRemoteDataSource.updateAdminUniversityStatus(item.id, !item.active)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { load() },
                    { err -> _uiState.update { it.copy(toastMessage = "Cập nhật thất bại: ${err.message}") } }
                )
        )
    }

    fun delete(item: AdminUniversityItem) {
        disposables.add(
            adminRemoteDataSource.deleteAdminUniversity(item.id)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(toastMessage = "Đã xóa ${item.shortName}") }
                        load()
                    },
                    { err -> _uiState.update { it.copy(toastMessage = "Không thể xóa trường (có thể đang được sử dụng): ${err.message}") } }
                )
        )
    }

    fun startReorder() {
        val st = _uiState.value
        val needsFullReload = st.searchQuery.isNotBlank() || st.statusFilter != "ALL"
        _uiState.update {
            it.copy(
                searchQuery = "",
                statusFilter = "ALL",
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
        val ids = _uiState.value.items.map { it.id }
        if (ids.isEmpty()) return
        _uiState.update { it.copy(saving = true) }
        disposables.add(
            adminRemoteDataSource.reorderAdminUniversities(ids)
                .map { list -> list.mapNotNull { mapUni(it) } }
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
                                toastMessage = "Đã lưu thứ tự trường đại học"
                            )
                        }
                    },
                    { err -> _uiState.update { it.copy(saving = false, toastMessage = "Lưu thứ tự thất bại: ${err.message}") } }
                )
        )
    }

    fun consumeToast() { _uiState.update { it.copy(toastMessage = null) } }

    private fun mapUni(m: Map<String, Any?>?): AdminUniversityItem? {
        if (m == null) return null
        val id = m["id"]?.toString()?.takeIf { it.isNotBlank() } ?: return null
        return AdminUniversityItem(
            id = id,
            name = m["name"]?.toString().orEmpty(),
            shortName = m["shortName"]?.toString().orEmpty(),
            province = m["province"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            address = m["address"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            website = m["website"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            latitude = (m["latitude"] as? Number)?.toDouble(),
            longitude = (m["longitude"] as? Number)?.toDouble(),
            sortOrder = (m["sortOrder"] as? Number)?.toInt() ?: 0,
            active = (m["isActive"] as? Boolean) ?: true
        )
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

private val UNI_STATUS_FILTERS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Đang bật"),
    AdminFilterOption("HIDDEN", "Đã ẩn")
)

@Composable
fun AdminUniversitiesScreen(
    viewModel: AdminUniversitiesViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var editing by remember { mutableStateOf<AdminUniversityItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AdminUniversityItem?>(null) }
    var actionTarget by remember { mutableStateOf<AdminUniversityItem?>(null) }
    val listState = rememberLazyListState()
    val canDragReorder = state.searchQuery.isBlank() && state.statusFilter == "ALL" && state.items.size > 1
    val dragDropState = rememberAdminDragDropState(
        lazyListState = listState,
        itemKeys = state.items.map { it.id },
        enabled = canDragReorder,
        onMove = viewModel::moveItem,
        onDragEnd = { moved -> if (moved) viewModel.saveOrder() },
        onBlockedDrag = {
            if (state.searchQuery.isNotBlank() || state.statusFilter != "ALL") {
                Toast.makeText(context, "Chọn \"Tất cả\" và xóa tìm kiếm để kéo sắp xếp vị trí", Toast.LENGTH_SHORT).show()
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
                Text("Quản lý trường đại học", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text(
                    "${state.items.size} trường • Nhấn giữ và kéo để sắp xếp",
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
            placeholder = "Tìm tên trường, tên viết tắt, tỉnh/thành...",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        AdminFilterChipsRow(options = UNI_STATUS_FILTERS, selected = state.statusFilter, onSelect = viewModel::selectStatus)

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(4) { AdminSkeletonCard() }
                }
                state.items.isEmpty() -> LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    state.errorMessage?.let { item { AdminErrorBanner(it, viewModel::load) } }
                    item {
                        AdminEmptyState(
                            title = "Chưa có trường đại học",
                            subtitle = "Nhấn nút Thêm trường để tạo trường đại học mới.",
                            icon = Icons.Rounded.School,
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
                    items(state.items, key = { it.id }) { uni ->
                        val contentAlpha = if (uni.active) 1f else 0.42f
                        AdminCard(
                            modifier = adminDraggableItemModifier(dragDropState, uni.id),
                            contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier.weight(1f).alpha(contentAlpha),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(uni.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            listOfNotNull(
                                                if (uni.sortOrder > 0) "#${uni.sortOrder}" else null,
                                                uni.shortName,
                                                uni.province
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!uni.address.isNullOrBlank()) {
                                            Text(uni.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                AdminMoreActionsButton(onClick = { actionTarget = uni })
                            }
                        }
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { editing = null; showForm = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Thêm trường") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }

    actionTarget?.let { item ->
        AdminItemActionsDialog(
            title = item.name,
            subtitle = listOfNotNull(item.shortName, item.province).joinToString(" • "),
            isActive = item.active,
            toggleLabel = "Hiển thị trường đại học",
            onToggle = { viewModel.toggle(item) },
            onEdit = { editing = item; showForm = true },
            onDelete = { deleting = item },
            onDismiss = { actionTarget = null }
        )
    }

    if (showForm) {
        UniversityEditorSheet(
            item = editing,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { name, shortName, province, address, lat, lng, active ->
                viewModel.save(editing, name, shortName, province, address, lat, lng, active)
                showForm = false
            }
        )
    }

    deleting?.let { item ->
        AdminConfirmDialog(
            title = "Xóa trường đại học?",
            message = "Bạn có chắc muốn xóa \"${item.name}\" (${item.shortName})?",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = { viewModel.delete(item); deleting = null },
            onDismiss = { deleting = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UniversityEditorSheet(
    item: AdminUniversityItem?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Boolean) -> Unit
) {
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var shortName by remember(item) { mutableStateOf(item?.shortName.orEmpty()) }
    var province by remember(item) { mutableStateOf(item?.province ?: "Hà Nội") }
    var address by remember(item) { mutableStateOf(item?.address.orEmpty()) }
    var lat by remember(item) { mutableStateOf(item?.latitude?.toString().orEmpty()) }
    var lng by remember(item) { mutableStateOf(item?.longitude?.toString().orEmpty()) }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (item == null) "Thêm trường đại học" else "Chỉnh sửa trường đại học",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            StudentTextField(value = name, onValueChange = { name = it; error = null }, label = "Tên đầy đủ của trường", errorText = error)
            StudentTextField(value = shortName, onValueChange = { shortName = it; error = null }, label = "Tên viết tắt (VD: HUST, UTC, NEU)")
            StudentTextField(value = province, onValueChange = { province = it }, label = "Tỉnh / Thành phố")
            StudentTextField(value = address, onValueChange = { address = it }, label = "Địa chỉ")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { StudentTextField(value = lat, onValueChange = { lat = it }, label = "Vĩ độ (Lat)") }
                Box(Modifier.weight(1f)) { StudentTextField(value = lng, onValueChange = { lng = it }, label = "Kinh độ (Lng)") }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Hiển thị cho sinh viên", fontWeight = FontWeight.Medium)
                StudentSwitch(checked = active, onCheckedChange = { active = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = {
                        if (name.isBlank() || shortName.isBlank()) {
                            error = "Vui lòng nhập tên trường và tên viết tắt"
                        } else {
                            onSave(name, shortName, province, address, lat, lng, active)
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                ) { Text(if (saving) "Đang lưu..." else "Lưu") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
