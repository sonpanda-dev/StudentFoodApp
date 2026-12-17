package com.example.studentfood.feature.home.chatbot

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.chat.ChatMessage
import com.example.studentfood.domain.model.place.AiPlaceRecommendation
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AI_SUGGESTIONS = listOf(
    "Tôi có 30K, ăn gì gần trường?",
    "Trời mưa nên ăn gì?",
    "Tìm quán ăn cho 4 người",
    "Quán nào mở sau 22h?",
    "Gợi ý quán có ưu đãi SV"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIChatScreen(
    uiState: AIChatUiState,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onClose: () -> Unit,
    onPlaceClick: (AiPlaceRecommendation) -> Unit,
    onRetry: () -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val listState = rememberLazyListState()
    var inputText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        val lastIdx = (uiState.messages.size + if (uiState.isLoading) 1 else 0) - 1
        if (lastIdx >= 0) {
            listState.animateScrollToItem(lastIdx)
        }
    }

    StudentAmbientBackground(
        glowHeight = 180.dp,
        containerColor = StudentTheme.colors.bottomSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL, vertical = dimens.spacingXs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trợ lý AI StudentFood",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Gợi ý quán ngon chuẩn gu sinh viên",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onClearChat, enabled = !uiState.isLoading) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Xóa hội thoại",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Đóng",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                itemsIndexed(
                    items = uiState.messages,
                    key = { idx, msg -> "${idx}_${msg.timestamp}_${msg.messageType}" }
                ) { _, message ->
                    ChatMessageItem(
                        message = message,
                        onPlaceClick = onPlaceClick
                    )
                }

                if (uiState.isLoading) {
                    item(key = "typing_indicator") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = dimens.radiusL,
                                    bottomStart = dimens.radiusL,
                                    bottomEnd = dimens.radiusL
                                ),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI đang suy nghĩ...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error retry bar
            if (uiState.errorMessage != null && !uiState.isLoading) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingXs),
                    shape = RoundedCornerShape(dimens.radiusM),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(start = dimens.spacingM, end = dimens.spacingXs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingS))
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        TextButton(onClick = onRetry) {
                            Text(
                                text = "Thử lại",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Quick Suggestion Chips
            val suggestions = uiState.quickPrompts.ifEmpty { AI_SUGGESTIONS }
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(suggestions, key = { it }) { suggestion ->
                    AssistChip(
                        onClick = { onSendMessage(suggestion) },
                        enabled = !uiState.isLoading,
                        shape = CircleShape,
                        label = {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val inputInteraction = remember { MutableInteractionSource() }
                val inputColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )

                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    enabled = !uiState.isLoading,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText.trim())
                                inputText = ""
                            }
                        }
                    ),
                    interactionSource = inputInteraction,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                ) { innerTextField ->
                    OutlinedTextFieldDefaults.DecorationBox(
                        value = inputText,
                        innerTextField = innerTextField,
                        enabled = !uiState.isLoading,
                        singleLine = false,
                        visualTransformation = VisualTransformation.None,
                        interactionSource = inputInteraction,
                        placeholder = {
                            Text(
                                text = "Hỏi AI gợi ý món ăn...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = inputColors,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        container = {
                            OutlinedTextFieldDefaults.Container(
                                enabled = !uiState.isLoading,
                                isError = false,
                                interactionSource = inputInteraction,
                                colors = inputColors,
                                shape = RoundedCornerShape(dimens.radiusXl)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.width(dimens.spacingS))

                Surface(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !uiState.isLoading && inputText.isNotBlank()) {
                            val text = inputText.trim()
                            inputText = ""
                            onSendMessage(text)
                        },
                    shape = CircleShape,
                    color = if (!uiState.isLoading && inputText.isNotBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Gửi",
                            tint = if (!uiState.isLoading && inputText.isNotBlank()) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: ChatMessage,
    onPlaceClick: (AiPlaceRecommendation) -> Unit
) {
    val dimens = StudentTheme.dimens
    val isUser = message.messageType == ChatMessage.MessageType.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!message.content.isNullOrBlank()) {
            Surface(
                modifier = Modifier.widthIn(max = 300.dp),
                shape = RoundedCornerShape(
                    topStart = if (isUser) dimens.radiusL else 4.dp,
                    topEnd = if (isUser) 4.dp else dimens.radiusL,
                    bottomStart = dimens.radiusL,
                    bottomEnd = dimens.radiusL
                ),
                color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (isUser) null else BorderStroke(
                    dimens.borderWidthS,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Text(
                    text = buildAiAnnotatedString(message.content.orEmpty()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            Text(
                text = formatChatTime(message.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        val recs = message.placeRecommendations.orEmpty().filterNotNull()
        if (recs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingM),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(recs, key = { it.placeId ?: it.placeName.orEmpty() }) { place ->
                    AiRecommendationCard(
                        place = place,
                        onClick = { onPlaceClick(place) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiRecommendationCard(
    place: AiPlaceRecommendation,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        Column {
            AsyncImage(
                model = place.imageUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_place_default,
                contentDescription = place.placeName,
                placeholder = painterResource(R.drawable.img_place_default),
                error = painterResource(R.drawable.img_place_default),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )
            Column(modifier = Modifier.padding(dimens.spacingM)) {
                Text(
                    text = place.placeName.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!place.shortDescription.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = place.shortDescription.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", place.rating)} (${place.totalReviews})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!place.priceRange.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = place.priceRange.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (place.latitude != null && place.longitude != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_location),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Có vị trí",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

private fun buildAiAnnotatedString(text: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var i = 0
    while (i < text.length) {
        if (text.startsWith("**", i)) {
            val end = text.indexOf("**", i + 2)
            if (end > i + 2) {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                builder.append(text.substring(i + 2, end))
                builder.pop()
                i = end + 2
                continue
            }
        }
        builder.append(text[i])
        i++
    }
    return builder.toAnnotatedString()
}

private fun formatChatTime(timestamp: Long): String {
    return try {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

// ==================== PREVIEWS ====================

private fun previewAiChatState() = AIChatUiState(
    messages = listOf(
        ChatMessage.ai("Xin chào! Bạn đang muốn tìm món gì quanh trường hôm nay?"),
        ChatMessage.user("Gợi ý quán bún đậu ngon dưới 50k gần Cầu Giấy"),
        ChatMessage.placeRecommendation(
            "Dưới đây là quán cực hợp túi tiền sinh viên cho bạn:",
            mutableListOf(
                AiPlaceRecommendation().apply {
                    placeId = "p1"
                    placeName = "Bún Đậu Mắm Tôm Phố Cổ"
                    shortDescription = "Đậu rán giòn, chả cốm thơm lừng"
                    rating = 4.9f
                    totalReviews = 128
                    priceRange = "30k - 50k"
                    latitude = 21.0369
                    longitude = 105.7826
                }
            )
        )
    ),
    isLoading = false
)

@Preview(showBackground = true, heightDp = 640, name = "AI Chat - Light")
@Composable
private fun AIChatLightPreview() {
    StudentTheme(darkTheme = false) {
        AIChatScreen(
            uiState = previewAiChatState(),
            onSendMessage = {},
            onClearChat = {},
            onClose = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 640, name = "AI Chat - Dark")
@Composable
private fun AIChatDarkPreview() {
    StudentTheme(darkTheme = true) {
        AIChatScreen(
            uiState = previewAiChatState(),
            onSendMessage = {},
            onClearChat = {},
            onClose = {},
            onPlaceClick = {}
        )
    }
}
