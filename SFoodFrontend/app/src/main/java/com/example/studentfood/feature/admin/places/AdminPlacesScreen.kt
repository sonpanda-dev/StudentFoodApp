package com.example.studentfood.feature.admin.places

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

data class AdminPlaceItem(
    val placeId: String,
    val name: String,
    val address: String,
    val phone: String?,
    val openingHours: String?,
    val description: String?,
    val rating: Double,
    val totalReviews: Int,
    val active: Boolean,
    val partner: Boolean,
    val verificationStatus: String,
    val ownerName: String?,
    val universityName: String?,
    val thumbnailUrl: String?
)

data class AdminPlaceMenuItem(
    val itemId: String,
    val name: String,
    val price: Double,
    val categoryName: String,
    val available: Boolean
)

data class AdminPlaceHighlightItem(
    val highlightId: String,
    val title: String,
    val content: String?
)

data class AdminPlaceMenuHighlightsState(
    val loading: Boolean = false,
    val menuItems: List<AdminPlaceMenuItem> = emptyList(),
    val highlights: List<AdminPlaceHighlightItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

data class AdminPlacesUiState(
    val items: List<AdminPlaceItem> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "ALL",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val saving: Boolean = false,
    val detailState: AdminPlaceMenuHighlightsState = AdminPlaceMenuHighlightsState(),
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminPlacesViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPlacesUiState())
    val uiState: StateFlow<AdminPlacesUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    init { load(false) }

    fun onSearchChange(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
        load(false)
    }

    fun selectStatus(s: String) {
        if (_uiState.value.statusFilter == s) return
        _uiState.update { it.copy(statusFilter = s) }
        load(false)
    }

    fun load(isRefresh: Boolean = false) {
        val st = _uiState.value
        _uiState.update {
            it.copy(isLoading = !isRefresh && it.items.isEmpty(), isRefreshing = isRefresh, errorMessage = null)
        }
        disposables.add(
            adminRemoteDataSource.getAdminPlaces(st.searchQuery.trim().takeIf { it.isNotEmpty() }, st.statusFilter, 0, 60)
                .map { page -> page.content.orEmpty().mapNotNull { mapPlace(it) } }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list -> _uiState.update { it.copy(items = list, isLoading = false, isRefreshing = false, errorMessage = null) } },
                    { err -> _uiState.update { it.copy(isLoading = false, isRefreshing = false, errorMessage = "Không thể tải quán ăn: ${err.message}") } }
                )
        )
    }

    fun updatePlace(place: AdminPlaceItem, name: String, address: String, phone: String, hours: String, partner: Boolean, active: Boolean) {
        val body = hashMapOf<String, Any>(
            "name" to name.trim(),
            "address" to address.trim(),
            "phone" to phone.trim(),
            "openingHours" to hours.trim(),
            "partner" to partner,
            "active" to active
        )
        _uiState.update { it.copy(saving = true) }
        disposables.add(
            adminRemoteDataSource.updateAdminPlace(place.placeId, body)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(saving = false, toastMessage = "Đã cập nhật quán \"${name.trim()}\"") }
                        load(true)
                    },
                    { err -> _uiState.update { it.copy(saving = false, toastMessage = "Cập nhật thất bại: ${err.message}") } }
                )
        )
    }

    fun toggleStatus(place: AdminPlaceItem) {
        disposables.add(
            adminRemoteDataSource.updateAdminPlaceStatus(place.placeId, !place.active)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(toastMessage = if (place.active) "Đã ẩn quán" else "Đã hiển thị lại quán") }
                        load(true)
                    },
                    { err -> _uiState.update { it.copy(toastMessage = "Thao tác thất bại: ${err.message}") } }
                )
        )
    }

    fun loadMenuAndHighlights(placeId: String) {
        _uiState.update { it.copy(detailState = AdminPlaceMenuHighlightsState(loading = true)) }
        disposables.add(
            adminRemoteDataSource.getAdminPlaceMenuHighlights(placeId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { map ->
                        val items = (map["menuItems"] as? List<*>)?.mapNotNull { raw ->
                            val m = raw as? Map<*, *> ?: return@mapNotNull null
                            val id = m["itemId"]?.toString() ?: return@mapNotNull null
                            AdminPlaceMenuItem(
                                itemId = id,
                                name = m["name"]?.toString().orEmpty(),
                                price = (m["price"] as? Number)?.toDouble() ?: 0.0,
                                categoryName = m["categoryName"]?.toString() ?: "Khác",
                                available = (m["available"] as? Boolean) ?: true
                            )
                        }.orEmpty()
                        val highlights = (map["highlights"] as? List<*>)?.mapNotNull { raw ->
                            val m = raw as? Map<*, *> ?: return@mapNotNull null
                            val id = m["highlightId"]?.toString() ?: return@mapNotNull null
                            AdminPlaceHighlightItem(id, m["title"]?.toString().orEmpty(), m["content"]?.toString())
                        }.orEmpty()
                        val cats = (map["categories"] as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
                        val tags = (map["tags"] as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
                        _uiState.update {
                            it.copy(detailState = AdminPlaceMenuHighlightsState(false, items, highlights, cats, tags))
                        }
                    },
                    { err ->
                        _uiState.update {
                            it.copy(
                                detailState = AdminPlaceMenuHighlightsState(loading = false),
                                toastMessage = "Không thể tải thực đơn quán: ${err.message}"
                            )
                        }
                    }
                )
        )
    }

    fun toggleMenuItem(placeId: String, item: AdminPlaceMenuItem) {
        disposables.add(
            adminRemoteDataSource.toggleAdminMenuItem(item.itemId, !item.available)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { loadMenuAndHighlights(placeId) },
                    { err -> _uiState.update { it.copy(toastMessage = "Lỗi cập nhật món: ${err.message}") } }
                )
        )
    }

    fun deleteMenuItem(placeId: String, item: AdminPlaceMenuItem) {
        disposables.add(
            adminRemoteDataSource.deleteAdminMenuItem(item.itemId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(toastMessage = "Đã xóa món \"${item.name}\"") }
                        loadMenuAndHighlights(placeId)
                    },
                    { err -> _uiState.update { it.copy(toastMessage = "Xóa món thất bại: ${err.message}") } }
                )
        )
    }

    fun deleteHighlight(placeId: String, h: AdminPlaceHighlightItem) {
        disposables.add(
            adminRemoteDataSource.deleteAdminHighlight(h.highlightId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(toastMessage = "Đã xóa điểm nổi bật") }
                        loadMenuAndHighlights(placeId)
                    },
                    { err -> _uiState.update { it.copy(toastMessage = "Xóa thất bại: ${err.message}") } }
                )
        )
    }

    fun consumeToast() { _uiState.update { it.copy(toastMessage = null) } }

    private fun mapPlace(m: Map<String, Any?>?): AdminPlaceItem? {
        if (m == null) return null
        val id = m["placeId"]?.toString()?.takeIf { it.isNotBlank() } ?: return null
        return AdminPlaceItem(
            placeId = id,
            name = m["name"]?.toString().orEmpty(),
            address = m["address"]?.toString().orEmpty(),
            phone = m["phone"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            openingHours = m["openingHours"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            description = m["description"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            rating = (m["rating"] as? Number)?.toDouble() ?: 0.0,
            totalReviews = (m["totalReviews"] as? Number)?.toInt() ?: 0,
            active = (m["isActive"] as? Boolean) ?: true,
            partner = (m["isPartner"] as? Boolean) ?: false,
            verificationStatus = m["verificationStatus"]?.toString()?.uppercase(Locale.ROOT) ?: "APPROVED",
            ownerName = m["ownerName"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            universityName = m["universityName"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            thumbnailUrl = m["thumbnailUrl"]?.toString()?.takeIf { it.isNotBlank() && it != "null" }
        )
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

private val PLACE_STATUS_FILTERS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Đang hiển thị"),
    AdminFilterOption("HIDDEN", "Đã ẩn"),
    AdminFilterOption("PARTNER", "Đối tác"),
    AdminFilterOption("PENDING", "Chờ duyệt")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPlacesScreen(
    viewModel: AdminPlacesViewModel,
    onBack: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var editingPlace by remember { mutableStateOf<AdminPlaceItem?>(null) }
    var managingMenuPlace by remember { mutableStateOf<AdminPlaceItem?>(null) }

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
                Text("Quản lý quán ăn & thực đơn", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("${state.items.size} quán ăn • Sửa thông tin, thực đơn, điểm nổi bật", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { viewModel.load(true) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = MaterialTheme.colorScheme.primary)
            }
        }

        StudentSearchField(
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchChange,
            placeholder = "Tìm tên quán, địa chỉ, chủ quán, trường...",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        AdminFilterChipsRow(options = PLACE_STATUS_FILTERS, selected = state.statusFilter, onSelect = viewModel::selectStatus)

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.load(true) },
            modifier = Modifier.weight(1f)
        ) {
            when {
                state.isLoading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(4) { AdminSkeletonCard() }
                }
                state.items.isEmpty() -> LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    state.errorMessage?.let { item { AdminErrorBanner(message = it, onRetry = { viewModel.load(true) }) } }
                    item {
                        AdminEmptyState(
                            title = "Không có quán ăn nào",
                            subtitle = "Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm.",
                            icon = Icons.Rounded.Storefront,
                            actionLabel = "Tải lại",
                            onAction = { viewModel.load(true) }
                        )
                    }
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.items, key = { it.placeId }) { place ->
                        AdminCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    if (!place.thumbnailUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = place.thumbnailUrl,
                                            contentDescription = place.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenPlaceDetail(place.placeId) }
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                place.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (place.partner) {
                                                Icon(Icons.Rounded.Verified, contentDescription = "Đối tác", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(place.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StudentTheme.colors.warning, modifier = Modifier.size(14.dp))
                                            Text("${String.format(Locale.US, "%.1f", place.rating)} (${place.totalReviews} ĐG)", style = MaterialTheme.typography.labelSmall)
                                            place.ownerName?.let {
                                                Text("• Chủ: $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    AdminStatusPill(status = if (place.active) "ACTIVE" else "HIDDEN")
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            managingMenuPlace = place
                                            viewModel.loadMenuAndHighlights(place.placeId)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Thực đơn", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { editingPlace = place },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Sửa", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.toggleStatus(place) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (place.active) MaterialTheme.colorScheme.error.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (place.active) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(if (place.active) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (place.active) "Ẩn" else "Hiện", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingPlace?.let { place ->
        PlaceEditSheet(
            place = place,
            saving = state.saving,
            onDismiss = { editingPlace = null },
            onOpenDetail = { editingPlace = null; onOpenPlaceDetail(place.placeId) },
            onSave = { name, address, phone, hours, partner, active ->
                viewModel.updatePlace(place, name, address, phone, hours, partner, active)
                editingPlace = null
            }
        )
    }

    managingMenuPlace?.let { place ->
        PlaceMenuHighlightsSheet(
            place = place,
            detailState = state.detailState,
            onDismiss = { managingMenuPlace = null },
            onToggleMenuItem = { viewModel.toggleMenuItem(place.placeId, it) },
            onDeleteMenuItem = { viewModel.deleteMenuItem(place.placeId, it) },
            onDeleteHighlight = { viewModel.deleteHighlight(place.placeId, it) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceEditSheet(
    place: AdminPlaceItem,
    saving: Boolean,
    onDismiss: () -> Unit,
    onOpenDetail: () -> Unit,
    onSave: (String, String, String, String, Boolean, Boolean) -> Unit
) {
    var name by remember(place) { mutableStateOf(place.name) }
    var address by remember(place) { mutableStateOf(place.address) }
    var phone by remember(place) { mutableStateOf(place.phone.orEmpty()) }
    var hours by remember(place) { mutableStateOf(place.openingHours.orEmpty()) }
    var partner by remember(place) { mutableStateOf(place.partner) }
    var active by remember(place) { mutableStateOf(place.active) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Chỉnh sửa quán ăn", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                TextButton(onClick = onOpenDetail) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Xem trang quán")
                }
            }
            StudentTextField(value = name, onValueChange = { name = it }, label = "Tên quán")
            StudentTextField(value = address, onValueChange = { address = it }, label = "Địa chỉ")
            StudentTextField(value = phone, onValueChange = { phone = it }, label = "Số điện thoại")
            StudentTextField(value = hours, onValueChange = { hours = it }, label = "Giờ mở cửa (VD: 08:00-22:00)")
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Quán đối tác (Verified Partner)", fontWeight = FontWeight.Medium)
                StudentSwitch(checked = partner, onCheckedChange = { partner = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Hiển thị trên ứng dụng", fontWeight = FontWeight.Medium)
                StudentSwitch(checked = active, onCheckedChange = { active = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = { if (name.isNotBlank() && address.isNotBlank()) onSave(name, address, phone, hours, partner, active) },
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                ) { Text(if (saving) "Đang lưu..." else "Lưu thay đổi") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceMenuHighlightsSheet(
    place: AdminPlaceItem,
    detailState: AdminPlaceMenuHighlightsState,
    onDismiss: () -> Unit,
    onToggleMenuItem: (AdminPlaceMenuItem) -> Unit,
    onDeleteMenuItem: (AdminPlaceMenuItem) -> Unit,
    onDeleteHighlight: (AdminPlaceHighlightItem) -> Unit
) {
    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Thực đơn & Điểm nổi bật", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text(place.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)

            if (detailState.categories.isNotEmpty() || detailState.tags.isNotEmpty()) {
                Text(
                    "Danh mục: ${detailState.categories.ifEmpty { listOf("Chưa gán") }.joinToString(", ")} • Nhãn: ${detailState.tags.ifEmpty { listOf("Chưa gán") }.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (detailState.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                Text("Thực đơn (${detailState.menuItems.size} món)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                if (detailState.menuItems.isEmpty()) {
                    Text("Quán chưa có món ăn nào trong thực đơn.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    detailState.menuItems.forEach { item ->
                        val priceStr = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(item.price.toLong()) + "đ"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                    Text("$priceStr • ${item.categoryName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StudentSwitch(checked = item.available, onCheckedChange = { onToggleMenuItem(item) })
                                IconButton(onClick = { onDeleteMenuItem(item) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Xóa món", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Điểm nổi bật (${detailState.highlights.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                if (detailState.highlights.isEmpty()) {
                    Text("Quán chưa có điểm nổi bật nào.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    detailState.highlights.forEach { h ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(h.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                    if (!h.content.isNullOrBlank()) {
                                        Text(h.content, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    }
                                }
                                IconButton(onClick = { onDeleteHighlight(h) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
