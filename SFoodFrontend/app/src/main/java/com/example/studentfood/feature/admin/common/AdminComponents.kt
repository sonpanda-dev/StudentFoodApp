package com.example.studentfood.feature.admin.common

import android.text.format.DateUtils
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.example.studentfood.core.ui.components.StudentEmptyState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale

// =================================================================================================
// STATUS BADGES
// =================================================================================================

@Composable
fun AdminStatusPill(
    status: String?,
    modifier: Modifier = Modifier
) {
    val colors = StudentTheme.colors
    val normalized = status?.trim()?.uppercase(Locale.ROOT).orEmpty()
    val (label, containerColor, contentColor) = when (normalized) {
        "PENDING" -> Triple("Đang chờ", colors.statusClosingContainer, colors.statusClosing)
        "REVIEWING" -> Triple("Đang xem xét", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        "REQUEST_MORE_INFO" -> Triple("Cần thêm TT", colors.statusClosingContainer, colors.statusClosing)
        "DELETE_PENDING" -> Triple("Yêu cầu xóa", colors.statusClosedContainer, colors.statusClosed)
        "APPROVED", "RESOLVED", "ACTIVE", "FINDING" -> Triple(
            when (normalized) {
                "RESOLVED" -> "Đã xử lý"
                "ACTIVE" -> "Hiển thị"
                "FINDING" -> "Đang tìm"
                else -> "Đã duyệt"
            },
            colors.statusOpenContainer,
            colors.statusOpen
        )
        "MATCHED" -> Triple(
            "Đã ghép kèo",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        "HIDDEN", "EXPIRED", "CANCELLED" -> Triple(
            when (normalized) {
                "HIDDEN" -> "Đã ẩn"
                "EXPIRED" -> "Hết hạn"
                else -> "Đã hủy"
            },
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        "REJECTED", "BANNED" -> Triple(
            if (normalized == "BANNED") "Đã khóa" else "Từ chối",
            colors.statusClosedContainer,
            colors.statusClosed
        )
        else -> Triple(
            status?.takeIf { it.isNotBlank() } ?: "Không rõ",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// =================================================================================================
// FILTER CHIPS ROW
// =================================================================================================

data class AdminFilterOption<T>(
    val value: T,
    val label: String,
    val count: Int? = null
)

@Composable
fun <T> AdminFilterChipsRow(
    options: List<AdminFilterOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option.value == selected
            val displayLabel = if (option.count != null && option.count > 0) {
                "${option.label} (${option.count})"
            } else {
                option.label
            }
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option.value) },
                label = {
                    Text(
                        text = displayLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

// =================================================================================================
// CARD CONTAINER & INFO ROW
// =================================================================================================

@Composable
fun AdminCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable () -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        shadowElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun AdminInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = valueColor
            )
        }
    }
}

// =================================================================================================
// EMPTY / ERROR / LOADING STATES
// =================================================================================================

@Composable
fun AdminEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    StudentEmptyState(
        title = title,
        message = subtitle,
        modifier = modifier.fillMaxWidth(),
        icon = icon,
        iconContainerSize = 68.dp,
        iconSize = 32.dp,
        actionLabel = actionLabel,
        actionIcon = if (!actionLabel.isNullOrBlank() && onAction != null) Icons.Rounded.Refresh else null,
        actionOutlined = true,
        onAction = onAction,
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 48.dp)
    )
}

@Composable
fun AdminErrorBanner(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) {
                Text(
                    text = "Thử lại",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AdminSkeletonCard(modifier: Modifier = Modifier) {
    val shimmer = StudentTheme.colors.shimmerBase
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmer)
                )
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(20.dp)
                        .clip(CircleShape)
                        .background(shimmer)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmer)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmer)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmer)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmer)
                )
            }
        }
    }
}

// =================================================================================================
// DIALOGS
// =================================================================================================

@Composable
fun AdminConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isDestructive) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = if (isDestructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminReasonDialog(
    title: String,
    message: String,
    placeholder: String,
    confirmText: String,
    quickReasons: List<String> = emptyList(),
    required: Boolean = true,
    isDestructive: Boolean = true,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (quickReasons.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickReasons.forEach { preset ->
                            Surface(
                                shape = CircleShape,
                                color = if (reason == preset) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        reason = preset
                                        showError = false
                                    }
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reason == preset) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        if (it.isNotBlank()) showError = false
                    },
                    placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Vui lòng nhập nội dung lý do") }
                    } else null,
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = reason.trim()
                    if (required && trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onConfirm(trimmed)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = if (isDestructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun AdminMoreActionsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Tùy chọn"
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AdminItemActionsDialog(
    title: String,
    subtitle: String? = null,
    isActive: Boolean,
    toggleLabel: String = "Hiển thị trên ứng dụng",
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var localActive by remember(isActive) { mutableStateOf(isActive) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // 1. Toggle switch row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (localActive) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = if (localActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = toggleLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (localActive) "Đang bật" else "Đã tắt",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StudentSwitch(
                            checked = localActive,
                            onCheckedChange = { next ->
                                localActive = next
                                onToggle()
                            }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // 2. Edit action row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onEdit()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Chỉnh sửa",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 3. Delete action row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onDelete()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Xóa",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}

// =================================================================================================
// LONG-PRESS DRAG & DROP REORDER (HOME-SCREEN STYLE)
// =================================================================================================

class AdminDragDropState(
    val lazyListState: LazyListState,
    private val getKeys: () -> List<Any>,
    private val getEnabled: () -> Boolean,
    private val onMove: (Int, Int) -> Unit,
    private val onDragEnd: (Boolean) -> Unit,
    private val onBlockedDrag: () -> Unit,
    private val haptic: HapticFeedback
) {
    var draggingKey by mutableStateOf<Any?>(null)
        private set

    private var initialItemOffset by mutableIntStateOf(0)
    private var initialItemSize by mutableIntStateOf(0)
    private var totalDraggedDistance by mutableFloatStateOf(0f)
    private var didMove by mutableStateOf(false)

    val draggingItemTranslationY: Float
        get() {
            val key = draggingKey ?: return 0f
            val currentInfo = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
                ?: return totalDraggedDistance
            return (initialItemOffset + totalDraggedDistance) - currentInfo.offset
        }

    fun onDragStart(offset: Offset) {
        val touchYInList = offset.y + lazyListState.layoutInfo.viewportStartOffset
        val keySet = getKeys().toHashSet()
        val hitItem = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.key in keySet && touchYInList >= item.offset && touchYInList <= (item.offset + item.size)
        } ?: return

        if (!getEnabled()) {
            onBlockedDrag()
            return
        }

        draggingKey = hitItem.key
        initialItemOffset = hitItem.offset
        initialItemSize = hitItem.size
        totalDraggedDistance = 0f
        didMove = false
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun onDrag(dragAmountY: Float) {
        if (draggingKey == null) return
        totalDraggedDistance += dragAmountY
        checkForSwap()
    }

    fun checkForSwap() {
        val key = draggingKey ?: return
        val keys = getKeys()
        val fromDataIdx = keys.indexOf(key)
        if (fromDataIdx == -1) return

        val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
        val currentLazyItem = visibleItems.firstOrNull { it.key == key } ?: return

        val draggedTop = initialItemOffset + totalDraggedDistance
        val draggedCenter = draggedTop + initialItemSize * 0.5f

        val keyToDataIdx = keys.withIndex().associate { it.value to it.index }

        // Check downward crossing first (furthest crossed item)
        val downTarget = visibleItems.lastOrNull { item ->
            if (item.key == key) return@lastOrNull false
            val targetDataIdx = keyToDataIdx[item.key] ?: return@lastOrNull false
            if (targetDataIdx <= fromDataIdx) return@lastOrNull false
            val threshold = maxOf(
                item.offset + item.size * 0.5f,
                item.offset + item.size - initialItemSize * 0.5f
            )
            draggedCenter > threshold
        }

        // Check upward crossing (furthest crossed item)
        val upTarget = if (downTarget == null) {
            visibleItems.firstOrNull { item ->
                if (item.key == key) return@firstOrNull false
                val targetDataIdx = keyToDataIdx[item.key] ?: return@firstOrNull false
                if (targetDataIdx >= fromDataIdx) return@firstOrNull false
                val threshold = minOf(
                    item.offset + item.size * 0.5f,
                    item.offset + initialItemSize * 0.5f
                )
                draggedCenter < threshold
            }
        } else null

        val targetLazyItem = downTarget ?: upTarget ?: return
        val toDataIdx = keyToDataIdx[targetLazyItem.key] ?: return
        if (toDataIdx == fromDataIdx) return

        val firstVisibleIndex = lazyListState.firstVisibleItemIndex
        val firstVisibleOffset = lazyListState.firstVisibleItemScrollOffset

        onMove(fromDataIdx, toDataIdx)
        didMove = true
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        if (currentLazyItem.index == firstVisibleIndex || targetLazyItem.index == firstVisibleIndex) {
            lazyListState.requestScrollToItem(firstVisibleIndex, firstVisibleOffset)
        }
    }

    fun checkOverscroll(): Float {
        if (draggingKey == null) return 0f
        val layoutInfo = lazyListState.layoutInfo
        val viewportStart = layoutInfo.viewportStartOffset.toFloat()
        val viewportEnd = layoutInfo.viewportEndOffset.toFloat()
        val draggedTop = initialItemOffset + totalDraggedDistance
        val draggedBottom = draggedTop + initialItemSize
        val edgeThreshold = 150f

        return when {
            draggedBottom > viewportEnd - edgeThreshold -> {
                val ratio = ((draggedBottom - (viewportEnd - edgeThreshold)) / edgeThreshold).coerceIn(0f, 1.5f)
                ratio * 24f
            }
            draggedTop < viewportStart + edgeThreshold -> {
                val ratio = (((viewportStart + edgeThreshold) - draggedTop) / edgeThreshold).coerceIn(0f, 1.5f)
                -ratio * 24f
            }
            else -> 0f
        }
    }

    fun onDragInterrupted() {
        if (draggingKey != null) {
            val moved = didMove
            draggingKey = null
            initialItemOffset = 0
            initialItemSize = 0
            totalDraggedDistance = 0f
            didMove = false
            onDragEnd(moved)
        }
    }
}

@Composable
fun rememberAdminDragDropState(
    lazyListState: LazyListState,
    itemKeys: List<Any>,
    enabled: Boolean = true,
    onMove: (Int, Int) -> Unit,
    onDragEnd: (Boolean) -> Unit,
    onBlockedDrag: () -> Unit = {}
): AdminDragDropState {
    val haptic = LocalHapticFeedback.current
    val currentKeys by rememberUpdatedState(itemKeys)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnBlocked by rememberUpdatedState(onBlockedDrag)

    val state = remember(lazyListState) {
        AdminDragDropState(
            lazyListState = lazyListState,
            getKeys = { currentKeys },
            getEnabled = { currentEnabled },
            onMove = { from, to -> currentOnMove(from, to) },
            onDragEnd = { moved -> currentOnDragEnd(moved) },
            onBlockedDrag = { currentOnBlocked() },
            haptic = haptic
        )
    }

    LaunchedEffect(state.draggingKey) {
        while (state.draggingKey != null) {
            val overscroll = state.checkOverscroll()
            if (overscroll != 0f) {
                lazyListState.scrollBy(overscroll)
                state.checkForSwap()
            }
            withFrameNanos { }
        }
    }

    return state
}

fun Modifier.adminDragDropContainer(dragDropState: AdminDragDropState): Modifier =
    this.pointerInput(dragDropState) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> dragDropState.onDragStart(offset) },
            onDrag = { change, dragAmount ->
                change.consume()
                dragDropState.onDrag(dragAmount.y)
            },
            onDragEnd = { dragDropState.onDragInterrupted() },
            onDragCancel = { dragDropState.onDragInterrupted() }
        )
    }

@Composable
fun LazyItemScope.adminDraggableItemModifier(
    dragDropState: AdminDragDropState,
    key: Any
): Modifier {
    val isDragging = dragDropState.draggingKey == key
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        label = "drag_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isDragging) 14.dp else 0.dp,
        label = "drag_elevation"
    )
    val density = LocalDensity.current
    val primaryColor = MaterialTheme.colorScheme.primary

    return if (isDragging) {
        Modifier
            .zIndex(1f)
            .graphicsLayer {
                translationY = dragDropState.draggingItemTranslationY
                scaleX = scale
                scaleY = scale
                shadowElevation = with(density) { elevation.toPx() }
                shape = RoundedCornerShape(16.dp)
                clip = false
            }
            .border(
                width = 2.dp,
                color = primaryColor,
                shape = RoundedCornerShape(16.dp)
            )
    } else {
        Modifier.animateItem()
    }
}

// =================================================================================================
// FORMATTERS & PARSERS
// =================================================================================================

object AdminFormatters {
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault())

    fun formatDateTime(timestamp: Long): String {
        if (timestamp <= 0L) return "Gần đây"
        return synchronized(dateTimeFormat) {
            dateTimeFormat.format(Date(timestamp))
        }
    }

    fun formatRelativeTime(timestamp: Long): String {
        if (timestamp <= 0L) return "Gần đây"
        return DateUtils.getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
    }

    fun formatCompactNumber(number: Long): String {
        return when {
            number >= 1_000_000L -> String.format(Locale.US, "%.1fM", number / 1_000_000.0)
            number >= 1_000L -> String.format(Locale.getDefault(), "%,d", number)
            else -> number.toString()
        }
    }

    fun parseTimestamp(value: Any?): Long {
        if (value == null) return 0L
        if (value is Number) return value.toLong()
        val raw = value.toString().trim()
        if (raw.isEmpty()) return 0L
        raw.toDoubleOrNull()?.let { return it.toLong() }
        return runCatching { Instant.parse(raw).toEpochMilli() }.getOrDefault(0L)
    }
}
