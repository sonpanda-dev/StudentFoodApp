package com.example.studentfood.feature.owner.community

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.data.remote.datasource.OwnerRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminFormatters
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject

enum class OwnerReviewFilter(val label: String, val repliedParam: Boolean?) {
    ALL("Tất cả", null),
    UNREPLIED("Chờ phản hồi", false),
    REPLIED("Đã phản hồi", true)
}

data class OwnerCommunityOverview(
    val placeId: String = "",
    val placeName: String = "",
    val address: String = "",
    val ratingAverage: Double = 0.0,
    val totalReviews: Int = 0,
    val totalFavorites: Int = 0
)

data class OwnerCommunityReviewItem(
    val reviewId: String,
    val userId: String?,
    val userName: String,
    val userAvatar: String?,
    val rating: Double,
    val content: String,
    val mediaUrls: List<String>,
    val createdAtMillis: Long,
    val ownerReply: String?,
    val ownerReplyAtMillis: Long,
    val isReplied: Boolean
)

data class OwnerCommunityReviewsUiState(
    val overview: OwnerCommunityOverview? = null,
    val reviews: List<OwnerCommunityReviewItem> = emptyList(),
    val filter: OwnerReviewFilter = OwnerReviewFilter.ALL,
    val unrepliedCount: Int = 0,
    val isLoading: Boolean = true,
    val isSubmittingReply: Boolean = false,
    val noPlaceLinked: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class OwnerCommunityReviewsViewModel @Inject constructor(
    private val ownerRemoteDataSource: OwnerRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerCommunityReviewsUiState())
    val uiState: StateFlow<OwnerCommunityReviewsUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    init {
        loadAll()
    }

    fun selectFilter(filter: OwnerReviewFilter) {
        if (_uiState.value.filter == filter) return
        _uiState.update { it.copy(filter = filter) }
        loadReviews(filter)
    }

    fun loadAll() {
        val currentFilter = _uiState.value.filter
        _uiState.update { it.copy(isLoading = true, errorMessage = null, noPlaceLinked = false) }
        loadOverview()
        loadReviews(currentFilter)
        refreshUnrepliedCount()
    }

    private fun loadOverview() {
        disposables.add(
            ownerRemoteDataSource.getDashboardOverview()
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { map ->
                        val placeId = map["placeId"]?.toString().orEmpty()
                        if (placeId.isNotBlank()) {
                            _uiState.update {
                                it.copy(
                                    overview = OwnerCommunityOverview(
                                        placeId = placeId,
                                        placeName = map["placeName"]?.toString().orEmpty(),
                                        address = map["address"]?.toString().orEmpty(),
                                        ratingAverage = (map["ratingAverage"] as? Number)?.toDouble() ?: 0.0,
                                        totalReviews = (map["totalReviews"] as? Number)?.toInt() ?: 0,
                                        totalFavorites = (map["totalFavoritesCount"] as? Number)?.toInt() ?: 0
                                    ),
                                    noPlaceLinked = false
                                )
                            }
                        }
                    },
                    { err ->
                        val msg = err.message.orEmpty()
                        if (msg.contains("404") || msg.contains("NO_PLACE", true)) {
                            _uiState.update { it.copy(noPlaceLinked = true, isLoading = false) }
                        }
                    }
                )
        )
    }

    private fun loadReviews(filter: OwnerReviewFilter) {
        _uiState.update { it.copy(isLoading = it.reviews.isEmpty(), errorMessage = null) }
        disposables.add(
            ownerRemoteDataSource.getOwnerReviews(filter.repliedParam, 0, 50)
                .map { page -> page.content.orEmpty().mapNotNull(::mapReview) }
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { items ->
                        _uiState.update { st ->
                            val nextUnreplied = when (filter) {
                                OwnerReviewFilter.ALL -> items.count { !it.isReplied }
                                OwnerReviewFilter.UNREPLIED -> items.size
                                OwnerReviewFilter.REPLIED -> st.unrepliedCount
                            }
                            st.copy(
                                reviews = items,
                                unrepliedCount = nextUnreplied,
                                isLoading = false,
                                noPlaceLinked = false,
                                errorMessage = null
                            )
                        }
                    },
                    { err ->
                        val msg = err.message.orEmpty()
                        if (msg.contains("404") || msg.contains("NO_PLACE", true)) {
                            _uiState.update { it.copy(isLoading = false, noPlaceLinked = true, reviews = emptyList()) }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Không thể tải đánh giá khách hàng: $msg"
                                )
                            }
                        }
                    }
                )
        )
    }

    private fun refreshUnrepliedCount() {
        disposables.add(
            ownerRemoteDataSource.getOwnerReviews(false, 0, 1)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { page ->
                        val total = page.totalElements.toInt()
                        _uiState.update { it.copy(unrepliedCount = total) }
                    },
                    { /* silent */ }
                )
        )
    }

    fun submitReply(reviewId: String, replyText: String) {
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { it.copy(isSubmittingReply = true) }
        disposables.add(
            ownerRemoteDataSource.replyReview(reviewId, mapOf("reply" to trimmed))
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update {
                            it.copy(
                                isSubmittingReply = false,
                                toastMessage = "Đã gửi phản hồi tới khách hàng"
                            )
                        }
                        loadReviews(_uiState.value.filter)
                        refreshUnrepliedCount()
                    },
                    { err ->
                        _uiState.update {
                            it.copy(
                                isSubmittingReply = false,
                                toastMessage = "Gửi phản hồi thất bại: ${err.message}"
                            )
                        }
                    }
                )
        )
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mapReview(m: Map<String, Any?>?): OwnerCommunityReviewItem? {
        if (m == null) return null
        val id = m["reviewId"]?.toString()?.takeIf { it.isNotBlank() } ?: return null
        val reply = m["ownerReply"]?.toString()?.takeIf { it.isNotBlank() && it != "null" }
        val media = (m["mediaUrls"] as? List<*>)?.mapNotNull { it?.toString()?.takeIf(String::isNotBlank) }.orEmpty()
        return OwnerCommunityReviewItem(
            reviewId = id,
            userId = m["userId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            userName = m["userName"]?.toString()?.takeIf { it.isNotBlank() } ?: "Khách hàng",
            userAvatar = m["userAvatar"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
            rating = (m["rating"] as? Number)?.toDouble() ?: 0.0,
            content = m["content"]?.toString().orEmpty(),
            mediaUrls = media,
            createdAtMillis = AdminFormatters.parseTimestamp(m["createdAt"]),
            ownerReply = reply,
            ownerReplyAtMillis = AdminFormatters.parseTimestamp(m["ownerReplyAt"]),
            isReplied = (m["replied"] as? Boolean) ?: (m["isReplied"] as? Boolean) ?: (reply != null)
        )
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

@Composable
fun OwnerCommunityReviewsRoute(
    viewModel: OwnerCommunityReviewsViewModel,
    onOpenCreatePost: () -> Unit,
    onOpenCreateVideo: () -> Unit,
    onOpenPlaceDetail: (placeId: String) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit,
    onOpenChatWithUser: (userId: String, userName: String) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onGoToManagePlace: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var replyingReview by remember { mutableStateOf<OwnerCommunityReviewItem?>(null) }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.takeIf { it.isNotBlank() }?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    if (state.noPlaceLinked) {
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Chưa liên kết quán ăn",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Liên kết hoặc tạo quán ăn của bạn để xem đánh giá từ sinh viên, phản hồi trực tiếp và quảng bá quán trên Cộng đồng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onGoToManagePlace,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Đi tới Quản lý quán")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Overview card + quick post/video shortcuts
        item {
            OwnerCommunityHeaderCard(
                overview = state.overview,
                unrepliedCount = state.unrepliedCount,
                onRefresh = viewModel::loadAll,
                onOpenPlace = {
                    state.overview?.placeId?.takeIf { it.isNotBlank() }?.let(onOpenPlaceDetail)
                },
                onCreatePost = onOpenCreatePost,
                onCreateVideo = onOpenCreateVideo
            )
        }

        // 2. Filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OwnerReviewFilter.entries.forEach { filter ->
                    val label = if (filter == OwnerReviewFilter.UNREPLIED && state.unrepliedCount > 0) {
                        "${filter.label} (${state.unrepliedCount})"
                    } else {
                        filter.label
                    }
                    FilterChip(
                        selected = state.filter == filter,
                        onClick = { viewModel.selectFilter(filter) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // 3. Loading / Error / Empty / Reviews list
        when {
            state.isLoading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            state.errorMessage != null -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::loadAll) {
                                Text("Thử lại")
                            }
                        }
                    }
                }
            }

            state.reviews.isEmpty() -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RateReview,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = when (state.filter) {
                                    OwnerReviewFilter.UNREPLIED -> "Tuyệt vời! Đã phản hồi hết đánh giá"
                                    OwnerReviewFilter.REPLIED -> "Chưa có phản hồi nào"
                                    OwnerReviewFilter.ALL -> "Quán chưa có đánh giá từ khách hàng"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Hãy đăng bài viết hoặc video giới thiệu món ngon để thu hút sinh viên đến trải nghiệm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            else -> {
                items(state.reviews, key = { it.reviewId }) { review ->
                    OwnerReviewCard(
                        review = review,
                        onOpenUser = { review.userId?.let(onOpenUserProfile) },
                        onOpenImage = onOpenImageFull,
                        onReplyClick = { replyingReview = review },
                        onChatClick = {
                            review.userId?.let { uid -> onOpenChatWithUser(uid, review.userName) }
                        }
                    )
                }
            }
        }
    }

    replyingReview?.let { target ->
        OwnerReplyReviewDialog(
            review = target,
            submitting = state.isSubmittingReply,
            onDismiss = { replyingReview = null },
            onSubmit = { text ->
                viewModel.submitReply(target.reviewId, text)
                replyingReview = null
            }
        )
    }
}

@Composable
private fun OwnerCommunityHeaderCard(
    overview: OwnerCommunityOverview?,
    unrepliedCount: Int,
    onRefresh: () -> Unit,
    onOpenPlace: () -> Unit,
    onCreatePost: () -> Unit,
    onCreateVideo: () -> Unit
) {
    val studentColors = StudentTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !overview?.placeId.isNullOrBlank(), onClick = onOpenPlace)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !overview?.placeId.isNullOrBlank(), onClick = onOpenPlace)
                ) {
                    Text(
                        text = overview?.placeName?.takeIf { it.isNotBlank() } ?: "Quán ăn của bạn",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!overview?.address.isNullOrBlank()) {
                        Text(
                            text = overview?.address.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Làm mới",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // KPI row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OwnerMiniMetric(
                    label = "Điểm TB",
                    value = String.format(Locale.US, "%.1f ★", overview?.ratingAverage ?: 0.0),
                    accent = Color(0xFFE6A100),
                    modifier = Modifier.weight(1f)
                )
                OwnerMiniMetric(
                    label = "Đánh giá",
                    value = (overview?.totalReviews ?: 0).toString(),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                OwnerMiniMetric(
                    label = "Chờ trả lời",
                    value = unrepliedCount.toString(),
                    accent = if (unrepliedCount > 0) studentColors.statusClosing else studentColors.statusOpen,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Quick promotion / content shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCreatePost,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Đăng bài quán", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onCreateVideo,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Đăng video", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun OwnerMiniMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OwnerReviewCard(
    review: OwnerCommunityReviewItem,
    onOpenUser: () -> Unit,
    onOpenImage: (String) -> Unit,
    onReplyClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Customer avatar + name + rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = review.userAvatar ?: R.drawable.ic_user_bg,
                    contentDescription = review.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = !review.userId.isNullOrBlank(), onClick = onOpenUser)
                )
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !review.userId.isNullOrBlank(), onClick = onOpenUser)
                ) {
                    Text(
                        text = review.userName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AdminFormatters.formatRelativeTime(review.createdAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFF4D6)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFE6A100),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", review.rating),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF8C5B00)
                        )
                    }
                }
            }

            if (review.content.isNotBlank()) {
                Text(
                    text = review.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (review.mediaUrls.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(review.mediaUrls) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { onOpenImage(url) }
                        )
                    }
                }
            }

            // Existing owner reply
            if (!review.ownerReply.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Phản hồi của quán",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (review.ownerReplyAtMillis > 0L) {
                                Text(
                                    text = "• ${AdminFormatters.formatRelativeTime(review.ownerReplyAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = review.ownerReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Action row: Reply + Chat with customer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (review.isReplied) {
                    OutlinedButton(
                        onClick = onReplyClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sửa phản hồi")
                    }
                } else {
                    Button(
                        onClick = onReplyClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Phản hồi khách")
                    }
                }

                if (!review.userId.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onChatClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nhắn tin")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerReplyReviewDialog(
    review: OwnerCommunityReviewItem,
    submitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val quickReplies = remember {
        listOf(
            "Cảm ơn bạn đã ủng hộ quán ạ! Hẹn gặp lại bạn sớm nhé!",
            "Quán xin ghi nhận góp ý của bạn và sẽ cải thiện ngay ạ!",
            "Cảm ơn đánh giá chi tiết của bạn, quán rất trân trọng!"
        )
    }
    var replyText by remember(review.reviewId) { mutableStateOf(review.ownerReply.orEmpty()) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Phản hồi ${review.userName}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (review.content.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${review.content}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickReplies.forEach { preset ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    replyText = preset
                                    showError = false
                                }
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = replyText,
                    onValueChange = {
                        replyText = it
                        if (it.isNotBlank()) showError = false
                    },
                    placeholder = { Text("Nhập lời cảm ơn hoặc phản hồi từ quán...") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Vui lòng nhập nội dung phản hồi") }
                    } else null,
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (replyText.isBlank()) showError = true
                    else onSubmit(replyText)
                },
                enabled = !submitting,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (submitting) "Đang gửi..." else "Gửi phản hồi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) {
                Text("Hủy")
            }
        }
    )
}
