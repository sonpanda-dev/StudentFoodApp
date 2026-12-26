package com.example.studentfood.feature.admin.reviews

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject

data class AdminReviewItem(
    val reviewId: String,
    val placeId: String?,
    val placeName: String,
    val userId: String?,
    val authorName: String,
    val authorAvatar: String?,
    val rating: Double,
    val content: String,
    val images: List<String>,
    val ownerReply: String?,
    val likeCount: Int,
    val active: Boolean,
    val createdAt: Long
)

data class AdminReviewsUiState(
    val items: List<AdminReviewItem> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "ALL",
    val ratingFilter: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminReviewsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReviewsUiState())
    val uiState: StateFlow<AdminReviewsUiState> = _uiState.asStateFlow()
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

    fun selectRating(r: Int) {
        if (_uiState.value.ratingFilter == r) return
        _uiState.update { it.copy(ratingFilter = r) }
        load(false)
    }

    fun load(isRefresh: Boolean = false) {
        val st = _uiState.value
        _uiState.update { it.copy(isLoading = !isRefresh && it.items.isEmpty(), isRefreshing = isRefresh, errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminReviews(st.searchQuery.trim().takeIf { it.isNotEmpty() }, st.statusFilter, st.ratingFilter, 0, 60)
                .map { page -> page.content.orEmpty().mapNotNull { mapItem(it) } }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list -> _uiState.update { it.copy(items = list, isLoading = false, isRefreshing = false, errorMessage = null) } },
                    { err -> _uiState.update { it.copy(isLoading = false, isRefreshing = false, errorMessage = "Không thể tải đánh giá: ${err.message}") } }
                )
        )
    }

    fun toggleVisibility(item: AdminReviewItem, active: Boolean, reason: String? = null) {
        _uiState.update { it.copy(processingId = item.reviewId) }
        disposables.add(
            adminRemoteDataSource.updateAdminReviewStatus(item.reviewId, active, reason)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(processingId = null, toastMessage = if (active) "Đã khôi phục đánh giá" else "Đã ẩn đánh giá") }
                        load(true)
                    },
                    { err -> _uiState.update { it.copy(processingId = null, toastMessage = "Thao tác thất bại: ${err.message}") } }
                )
        )
    }

    fun delete(item: AdminReviewItem) {
        _uiState.update { it.copy(processingId = item.reviewId) }
        disposables.add(
            adminRemoteDataSource.deleteAdminReview(item.reviewId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(processingId = null, toastMessage = "Đã xóa vĩnh viễn đánh giá") }
                        load(true)
                    },
                    { err -> _uiState.update { it.copy(processingId = null, toastMessage = "Xóa thất bại: ${err.message}") } }
                )
        )
    }

    fun consumeToast() { _uiState.update { it.copy(toastMessage = null) } }

    private fun mapItem(m: Map<String, Any?>?): AdminReviewItem? {
        if (m == null) return null
        val id = m["reviewId"]?.toString()?.takeIf { it.isNotBlank() } ?: return null
        val imgs = (m["images"] as? List<*>)?.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } }.orEmpty()
        return AdminReviewItem(
            reviewId = id,
            placeId = m["placeId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            placeName = m["placeName"]?.toString() ?: "Quán ăn",
            userId = m["userId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            authorName = m["authorName"]?.toString() ?: "Ẩn danh",
            authorAvatar = m["authorAvatar"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            rating = (m["rating"] as? Number)?.toDouble() ?: 0.0,
            content = m["content"]?.toString().orEmpty(),
            images = imgs,
            ownerReply = m["ownerReply"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            likeCount = (m["likeCount"] as? Number)?.toInt() ?: 0,
            active = (m["isActive"] as? Boolean) ?: true,
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

private val REVIEW_STATUS_FILTERS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Hiển thị"),
    AdminFilterOption("HIDDEN", "Đã ẩn")
)

private val REVIEW_RATING_FILTERS = listOf(
    AdminFilterOption(0, "Mọi sao"),
    AdminFilterOption(1, "1★"),
    AdminFilterOption(2, "2★"),
    AdminFilterOption(3, "3★"),
    AdminFilterOption(4, "4★"),
    AdminFilterOption(5, "5★")
)

private val REVIEW_HIDE_REASONS = listOf(
    "Đánh giá spam / seeding ảo",
    "Ngôn từ công kích, xúc phạm",
    "Nội dung không liên quan đến quán ăn"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReviewsScreen(
    viewModel: AdminReviewsViewModel,
    onBack: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var hidingItem by remember { mutableStateOf<AdminReviewItem?>(null) }
    var deletingItem by remember { mutableStateOf<AdminReviewItem?>(null) }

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
                Text("Kiểm duyệt đánh giá", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("${state.items.size} đánh giá toàn hệ thống", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { viewModel.load(true) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = MaterialTheme.colorScheme.primary)
            }
        }

        StudentSearchField(
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchChange,
            placeholder = "Tìm nội dung đánh giá, quán ăn, người viết...",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        AdminFilterChipsRow(options = REVIEW_STATUS_FILTERS, selected = state.statusFilter, onSelect = viewModel::selectStatus)
        AdminFilterChipsRow(options = REVIEW_RATING_FILTERS, selected = state.ratingFilter, onSelect = viewModel::selectRating)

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
                            title = "Không có đánh giá nào",
                            subtitle = "Không tìm thấy đánh giá khớp bộ lọc hiện tại.",
                            icon = Icons.Rounded.RateReview,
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
                    items(state.items, key = { it.reviewId }) { rev ->
                        val isBusy = state.processingId == rev.reviewId
                        AdminCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = rev.authorAvatar,
                                        contentDescription = rev.authorName,
                                        placeholder = painterResource(R.drawable.ic_user_bg),
                                        error = painterResource(R.drawable.ic_user_bg),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(36.dp).clip(CircleShape).clickable { rev.userId?.let(onOpenUserProfile) }
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rev.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StudentTheme.colors.warning, modifier = Modifier.size(14.dp))
                                            Text("${String.format(Locale.US, "%.1f", rev.rating)} • ${AdminFormatters.formatDateTime(rev.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    AdminStatusPill(status = if (rev.active) "ACTIVE" else "HIDDEN")
                                }

                                Row(
                                    modifier = Modifier.clickable { rev.placeId?.let(onOpenPlaceDetail) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(rev.placeName, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                if (rev.content.isNotBlank()) {
                                    Text(rev.content, style = MaterialTheme.typography.bodySmall, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                }

                                if (rev.images.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rev.images.take(5).forEach { url ->
                                            AsyncImage(
                                                model = url,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(68.dp).clip(RoundedCornerShape(10.dp)).clickable { onOpenImageFull(url) }
                                            )
                                        }
                                    }
                                }

                                if (!rev.ownerReply.isNullOrBlank()) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                                        Text("Phản hồi chủ quán: ${rev.ownerReply}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (rev.active) {
                                        OutlinedButton(
                                            onClick = { hidingItem = rev },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Ẩn đánh giá", style = MaterialTheme.typography.labelMedium)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.toggleVisibility(rev, true) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Khôi phục", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { deletingItem = rev },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Xóa vĩnh viễn", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    hidingItem?.let { rev ->
        AdminReasonDialog(
            title = "Ẩn đánh giá vi phạm",
            message = "Ẩn đánh giá của \"${rev.authorName}\" tại \"${rev.placeName}\" và tự động tính lại điểm trung bình quán?",
            placeholder = "Nhập lý do ẩn...",
            confirmText = "Ẩn đánh giá",
            quickReasons = REVIEW_HIDE_REASONS,
            onConfirm = { reason ->
                hidingItem = null
                viewModel.toggleVisibility(rev, false, reason)
            },
            onDismiss = { hidingItem = null }
        )
    }

    deletingItem?.let { rev ->
        AdminConfirmDialog(
            title = "Xóa vĩnh viễn đánh giá?",
            message = "Xóa hoàn toàn đánh giá của \"${rev.authorName}\" và tính lại điểm trung bình quán?",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = { deletingItem = null; viewModel.delete(rev) },
            onDismiss = { deletingItem = null }
        )
    }
}
