package com.example.studentfood.feature.community.friends.chat

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.data.remote.datasource.FoodBuddyRemoteDataSource
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.community.common.CommunityTopBar
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

private val BUDDY_CHAT_PROMPTS = listOf(
    "📍 Chốt quán nào đây mọi người?",
    "⏰ Mấy giờ tập trung nhỉ?",
    "🛵 Mình đang qua rồi nhé!",
    "💸 Chia đều hay gọi riêng?"
)

data class BuddyChatMember(
    val userId: String,
    val fullName: String,
    val avatarUrl: String?,
    val role: String
)

data class BuddyChatMessageItem(
    val messageId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String?,
    val content: String,
    val createdAtMillis: Long
)

data class FoodBuddyChatUiState(
    val title: String = "Nhóm đi ăn tạm thời",
    val location: String = "",
    val inviteMessage: String = "",
    val status: String = "FINDING",
    val isHost: Boolean = false,
    val isClosed: Boolean = false,
    val members: List<BuddyChatMember> = emptyList(),
    val messages: List<BuddyChatMessageItem> = emptyList(),
    val isLoading: Boolean = true,
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class FoodBuddyChatViewModel @Inject constructor(
    private val foodBuddyRemoteDataSource: FoodBuddyRemoteDataSource,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodBuddyChatUiState())
    val uiState: StateFlow<FoodBuddyChatUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    val currentUserId: String
        get() = userRepository.getCurrentUser()?.userId.orEmpty()

    private var activeRequestId: String = ""

    fun init(requestId: String) {
        if (requestId.isBlank()) return
        if (activeRequestId == requestId && _uiState.value.messages.isNotEmpty()) return
        activeRequestId = requestId
        refreshAll(showLoader = true)
    }

    fun refreshAll(showLoader: Boolean = false) {
        val reqId = activeRequestId
        if (reqId.isBlank()) return
        if (showLoader) _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        disposables.add(
            foodBuddyRemoteDataSource.getTempChatInfo(reqId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { map ->
                        val membersRaw = map["members"] as? List<*>
                        val members = membersRaw.orEmpty().mapNotNull { entry ->
                            val m = entry as? Map<*, *> ?: return@mapNotNull null
                            val uid = m["userId"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            BuddyChatMember(
                                userId = uid,
                                fullName = m["fullName"]?.toString()?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                                avatarUrl = m["avatarUrl"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                                role = m["role"]?.toString() ?: "MEMBER"
                            )
                        }
                        _uiState.update {
                            it.copy(
                                title = map["title"]?.toString()?.takeIf { s -> s.isNotBlank() } ?: it.title,
                                location = map["location"]?.toString().orEmpty(),
                                inviteMessage = map["message"]?.toString().orEmpty(),
                                status = map["status"]?.toString() ?: "FINDING",
                                isHost = map["isHost"] as? Boolean ?: false,
                                isClosed = map["isClosed"] as? Boolean ?: false,
                                members = members,
                                errorMessage = null
                            )
                        }
                    },
                    { err ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Không thể mở nhóm chat tạm thời: ${err.message}"
                            )
                        }
                    }
                )
        )

        loadMessagesOnly()
    }

    fun loadMessagesOnly() {
        val reqId = activeRequestId
        if (reqId.isBlank()) return
        disposables.add(
            foodBuddyRemoteDataSource.getTempChatMessages(reqId, 0, 80)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { page ->
                        val list = page.content.orEmpty().mapNotNull { m ->
                            val mid = m["messageId"]?.toString() ?: return@mapNotNull null
                            BuddyChatMessageItem(
                                messageId = mid,
                                senderId = m["senderId"]?.toString().orEmpty(),
                                senderName = m["senderName"]?.toString()?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                                senderAvatar = m["senderAvatar"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                                content = m["content"]?.toString().orEmpty(),
                                createdAtMillis = AdminFormatters.parseTimestamp(m["createdAt"])
                            )
                        }.reversed()
                        _uiState.update {
                            it.copy(messages = list, isLoading = false, errorMessage = null)
                        }
                    },
                    { err ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = it.errorMessage ?: "Lỗi tải tin nhắn: ${err.message}")
                        }
                    }
                )
        )
    }

    fun sendMessage(content: String, onSent: () -> Unit = {}) {
        val trimmed = content.trim()
        val reqId = activeRequestId
        if (trimmed.isEmpty() || reqId.isBlank() || _uiState.value.isClosed) return

        _uiState.update { it.copy(isSending = true) }
        disposables.add(
            foodBuddyRemoteDataSource.sendTempChatMessage(reqId, trimmed)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { m ->
                        val newItem = BuddyChatMessageItem(
                            messageId = m["messageId"]?.toString() ?: System.currentTimeMillis().toString(),
                            senderId = m["senderId"]?.toString() ?: currentUserId,
                            senderName = m["senderName"]?.toString() ?: "Bạn",
                            senderAvatar = m["senderAvatar"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                            content = m["content"]?.toString() ?: trimmed,
                            createdAtMillis = AdminFormatters.parseTimestamp(m["createdAt"]).takeIf { it > 0L }
                                ?: System.currentTimeMillis()
                        )
                        _uiState.update { st ->
                            val exists = st.messages.any { it.messageId == newItem.messageId }
                            st.copy(
                                messages = if (exists) st.messages else st.messages + newItem,
                                isSending = false
                            )
                        }
                        onSent()
                    },
                    { err ->
                        _uiState.update {
                            it.copy(isSending = false, toastMessage = "Gửi tin nhắn thất bại: ${err.message}")
                        }
                    }
                )
        )
    }

    fun closeTemporaryChat() {
        val reqId = activeRequestId
        if (reqId.isBlank()) return
        disposables.add(
            foodBuddyRemoteDataSource.updateFoodBuddyStatus(reqId, "EXPIRED")
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update {
                            it.copy(
                                status = "EXPIRED",
                                isClosed = true,
                                toastMessage = "Đã kết thúc kèo và đóng phòng chat tạm thời."
                            )
                        }
                    },
                    { err ->
                        _uiState.update { it.copy(toastMessage = "Không thể đóng kèo: ${err.message}") }
                    }
                )
        )
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

@Composable
fun FoodBuddyChatRoute(
    viewModel: FoodBuddyChatViewModel,
    requestId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var showCloseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(requestId) {
        viewModel.init(requestId)
    }

    // Tự động đồng bộ tin nhắn mới mỗi 4 giây trong lúc mở phòng chat tạm thời
    LaunchedEffect(requestId, state.isClosed) {
        if (!state.isClosed) {
            while (true) {
                delay(4000L)
                viewModel.loadMessagesOnly()
            }
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.takeIf { it.isNotBlank() }?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    val dimens = StudentTheme.dimens
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
        ) {
            CommunityTopBar(
                title = state.title,
                subtitle = "${state.members.size.coerceAtLeast(1)} thành viên • Hội thoại tạm thời",
                onBack = onBack,
                trailingContent = {
                    IconButton(onClick = { viewModel.refreshAll(showLoader = false) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Làm mới",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (state.isHost && !state.isClosed) {
                        TextButton(onClick = { showCloseDialog = true }) {
                            Text(
                                text = "Đóng kèo",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Pinned Meetup Info Banner (location + approved group members)
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = state.location,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (state.members.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.members, key = { it.userId }) { member ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AsyncImage(
                                            model = member.avatarUrl ?: R.drawable.ic_user_bg,
                                            contentDescription = member.fullName,
                                            placeholder = painterResource(R.drawable.ic_user_bg),
                                            error = painterResource(R.drawable.ic_user_bg),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                        )
                                        Text(
                                            text = if (member.role == "HOST") "${member.fullName} (Chủ kèo)" else member.fullName,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Messages body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    state.isLoading && state.messages.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    state.errorMessage != null && state.messages.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { viewModel.refreshAll(showLoader = true) }) {
                                Text("Thử lại")
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(dimens.spacingM),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.messages, key = { it.messageId }) { msg ->
                                val isMe = viewModel.currentUserId.isNotBlank() && msg.senderId == viewModel.currentUserId
                                BuddyChatBubbleRow(
                                    message = msg,
                                    timeText = if (msg.createdAtMillis > 0L) timeFormatter.format(Date(msg.createdAtMillis)) else "",
                                    isMe = isMe
                                )
                            }
                        }
                    }
                }
            }

            if (state.isClosed) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Kèo đã kết thúc • Hội thoại tạm thời đã đóng",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimens.spacingM, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    items(BUDDY_CHAT_PROMPTS) { prompt ->
                        AssistChip(
                            onClick = { viewModel.sendMessage(prompt) },
                            label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                            shape = CircleShape
                        )
                    }
                }

                ChatInputBar(
                    value = inputText,
                    onValueChange = { inputText = it },
                    isSending = state.isSending,
                    placeholder = "Bàn giờ hẹn, chọn quán ăn cùng nhóm...",
                    onSendClick = {
                        val toSend = inputText
                        viewModel.sendMessage(toSend) { inputText = "" }
                    }
                )
            }
        }
    }

    if (showCloseDialog) {
        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            title = { Text("Kết thúc kèo & đóng chat?") },
            text = {
                Text("Sau khi đóng kèo, cuộc hội thoại tạm thời này sẽ khóa gửi tin nhắn mới và kèo sẽ ẩn khỏi danh sách tìm bạn.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCloseDialog = false
                        viewModel.closeTemporaryChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Đóng kèo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloseDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun BuddyChatBubbleRow(
    message: BuddyChatMessageItem,
    timeText: String,
    isMe: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMe) {
            AsyncImage(
                model = message.senderAvatar ?: R.drawable.ic_user_bg,
                contentDescription = message.senderName,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(6.dp))
        }

        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
            if (!isMe) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMe) 16.dp else 4.dp,
                    bottomEnd = if (isMe) 4.dp else 16.dp
                ),
                color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (isMe) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.widthIn(max = 268.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    if (timeText.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMe) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
