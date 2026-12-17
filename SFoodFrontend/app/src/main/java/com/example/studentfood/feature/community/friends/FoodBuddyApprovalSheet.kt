package com.example.studentfood.feature.community.friends

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.community.FoodBuddyRequest

/**
 * BottomSheet chi tiết kèo Đi ăn cùng:
 * - Nếu là Chủ kèo: duyệt (ACCEPTED) / từ chối (DECLINED) từng sinh viên xin đi cùng,
 *   mở nhóm chat tạm thời ngay khi đã duyệt ít nhất 1 bạn, chốt hoặc đóng kèo.
 * - Nếu là Sinh viên khác: xem thông tin kèo, danh sách bạn đã được duyệt, gửi/hủy yêu cầu xin đi cùng,
 *   và nút Vào nhóm chat tạm thời ngay sau khi được chủ kèo duyệt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodBuddyApprovalSheet(
    buddy: FoodBuddyRequest,
    isHost: Boolean,
    interestsState: FoodBuddyInterestsUiState,
    onDismiss: () -> Unit,
    onApprove: (userId: String) -> Unit,
    onDecline: (userId: String) -> Unit,
    onToggleInterest: () -> Unit,
    onOpenTempChat: () -> Unit,
    onUpdateStatus: (status: String) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit
) {
    val studentColors = StudentTheme.colors
    val pendingItems = interestsState.items.filter { it.status == "PENDING" }
    val acceptedItems = interestsState.items.filter { it.status == "ACCEPTED" }
    val declinedItems = interestsState.items.filter { it.status == "DECLINED" }

    val canOpenChat = (isHost && (acceptedItems.isNotEmpty() || buddy.acceptedCount > 0)) ||
        buddy.canAccessGroupChat ||
        "ACCEPTED".equals(buddy.myInterestStatus, ignoreCase = true)

    val mealLabel = when (buddy.mealType?.uppercase()) {
        "LUNCH" -> "Ăn trưa"
        "DINNER" -> "Ăn tối"
        "COFFEE", "TEA" -> "Trà sữa / Cafe"
        "SNACK", "COMBO" -> "Ăn vặt / Ghép combo"
        else -> "Đi ăn cùng"
    }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = buddy.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = buddy.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !buddy.userId.isNullOrBlank()) {
                            buddy.userId?.let(onOpenUserProfile)
                        }
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = buddy.userName?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isHost) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Chủ kèo",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "$mealLabel • ${if ("MATCHED".equals(buddy.status, true)) "Đã chốt kèo" else "Đang tìm bạn"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Invite message & location card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buddy.message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val loc = buddy.location?.takeIf { it.isNotBlank() }
                    if (loc != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = loc,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Primary Temporary Group Chat CTA when eligible
            if (canOpenChat) {
                val totalMembers = (if (acceptedItems.isNotEmpty()) acceptedItems.size else buddy.acceptedCount) + 1
                Button(
                    onClick = {
                        onDismiss()
                        onOpenTempChat()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Vào nhóm chat tạm thời ($totalMembers thành viên)")
                }
            } else if (!isHost) {
                when (buddy.myInterestStatus?.uppercase()) {
                    "PENDING" -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = studentColors.statusClosingContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Đã gửi yêu cầu xin đi cùng. Bạn sẽ vào được nhóm chat tạm thời sau khi chủ kèo duyệt.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = studentColors.statusClosing,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onToggleInterest) {
                                    Text("Hủy")
                                }
                            }
                        }
                    }
                    "DECLINED" -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Chủ kèo chưa duyệt yêu cầu đi cùng của bạn lần này.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> {
                        Button(
                            onClick = onToggleInterest,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Xin đi ăn cùng (chờ chủ kèo duyệt)")
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            if (interestsState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            } else if (interestsState.error != null) {
                Text(
                    text = interestsState.error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                // Pending section (Host can Approve / Decline!)
                if (isHost) {
                    Text(
                        text = "Đang chờ duyệt (${pendingItems.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (pendingItems.isEmpty()) {
                        Text(
                            text = "Chưa có sinh viên nào đang chờ duyệt.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        pendingItems.forEach { item ->
                            BuddyApplicantRow(
                                item = item,
                                isUpdating = interestsState.isUpdating,
                                showHostActions = true,
                                onApprove = { onApprove(item.userId) },
                                onDecline = { onDecline(item.userId) },
                                onOpenProfile = { onOpenUserProfile(item.userId) }
                            )
                        }
                    }
                }

                // Accepted members section
                Text(
                    text = "Nhóm đi ăn cùng đã duyệt (${acceptedItems.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (acceptedItems.isEmpty()) {
                    Text(
                        text = if (isHost) "Duyệt ít nhất 1 bạn ở trên để tự động mở phòng chat tạm thời bàn địa điểm ăn."
                        else "Chưa có thành viên nào được duyệt ngoài chủ kèo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    acceptedItems.forEach { item ->
                        BuddyApplicantRow(
                            item = item,
                            isUpdating = interestsState.isUpdating,
                            showHostActions = false,
                            onApprove = {},
                            onDecline = { if (isHost) onDecline(item.userId) },
                            allowRemove = isHost,
                            onOpenProfile = { onOpenUserProfile(item.userId) }
                        )
                    }
                }

                // Declined list (Host view only, collapsible/compact)
                if (isHost && declinedItems.isNotEmpty()) {
                    Text(
                        text = "Đã từ chối (${declinedItems.size})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    declinedItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.fullName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { onApprove(item.userId) },
                                enabled = !interestsState.isUpdating
                            ) {
                                Text("Duyệt lại")
                            }
                        }
                    }
                }

                // Host kèo status actions
                if (isHost) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!"MATCHED".equals(buddy.status, true)) {
                            OutlinedButton(
                                onClick = { onUpdateStatus("MATCHED") },
                                enabled = !interestsState.isUpdating,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Chốt đủ người")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onUpdateStatus("EXPIRED")
                                onDismiss()
                            },
                            enabled = !interestsState.isUpdating,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Kết thúc kèo")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun BuddyApplicantRow(
    item: FoodBuddyInterestItem,
    isUpdating: Boolean,
    showHostActions: Boolean,
    allowRemove: Boolean = false,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.avatarUrl ?: R.drawable.ic_user_bg,
                contentDescription = item.fullName,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onOpenProfile)
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile)
            ) {
                Text(
                    text = item.fullName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!item.universityName.isNullOrBlank()) {
                    Text(
                        text = item.universityName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            if (showHostActions) {
                Button(
                    onClick = onApprove,
                    enabled = !isUpdating,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Duyệt", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.width(6.dp))
                OutlinedButton(
                    onClick = onDecline,
                    enabled = !isUpdating,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Từ chối", modifier = Modifier.size(16.dp))
                }
            } else if (allowRemove) {
                TextButton(
                    onClick = onDecline,
                    enabled = !isUpdating
                ) {
                    Text("Gỡ", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = StudentTheme.colors.statusOpenContainer
                ) {
                    Text(
                        text = "Đã duyệt",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StudentTheme.colors.statusOpen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
