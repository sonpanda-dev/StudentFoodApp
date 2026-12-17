package com.example.studentfood.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Component Empty State dùng chung toàn app (Jetpack Compose).
 *
 * Bố cục căn giữa đồng nhất: Icon trong vòng tròn -> Tiêu đề -> Mô tả -> Nút hành động nhỏ (tùy chọn).
 * Hỗ trợ hiển thị trực tiếp trên màn hình hoặc bọc trong thẻ (`inCard = true`), dùng `ImageVector` hoặc `Painter`.
 */
@Composable
fun StudentEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector? = Icons.Rounded.Inbox,
    painter: Painter? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconContainerSize: Dp = 64.dp,
    iconSize: Dp = 30.dp,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionOutlined: Boolean = true,
    onAction: (() -> Unit)? = null,
    inCard: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 32.dp, vertical = 32.dp)
) {
    val dimens = StudentTheme.dimens

    val body: @Composable (Modifier) -> Unit = { innerModifier ->
        Column(
            modifier = innerModifier.padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (painter != null || icon != null) {
                Surface(
                    shape = CircleShape,
                    color = iconContainerColor,
                    modifier = Modifier.size(iconContainerSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            painter != null -> Icon(
                                painter = painter,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(iconSize)
                            )
                            icon != null -> Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(dimens.spacingM))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = titleColor,
                textAlign = TextAlign.Center
            )

            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(dimens.spacingXs))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(modifier = Modifier.height(dimens.spacingL))
                if (actionOutlined) {
                    OutlinedButton(
                        onClick = onAction,
                        shape = CircleShape,
                        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (actionIcon != null) {
                            Icon(
                                imageVector = actionIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                } else {
                    Button(
                        onClick = onAction,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (actionIcon != null) {
                            Icon(
                                imageVector = actionIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }

    if (inCard) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimens.radiusL),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        ) {
            body(Modifier.fillMaxWidth())
        }
    } else {
        body(modifier)
    }
}

/**
 * Component Error State dùng chung toàn app (xây dựng trên [StudentEmptyState]).
 * Hiển thị icon lỗi màu đỏ dịu, tiêu đề, thông báo lỗi và nút "Thử lại" nhỏ gọn căn giữa.
 */
@Composable
fun StudentErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = "Đã xảy ra lỗi",
    icon: ImageVector = Icons.Rounded.CloudOff,
    retryLabel: String = "Thử lại",
    onRetry: (() -> Unit)? = null,
    inCard: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 32.dp, vertical = 32.dp)
) {
    StudentEmptyState(
        title = title,
        message = message,
        modifier = modifier,
        icon = icon,
        iconContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
        iconTint = MaterialTheme.colorScheme.error,
        actionLabel = if (onRetry != null) retryLabel else null,
        actionIcon = if (onRetry != null) Icons.Rounded.Refresh else null,
        actionOutlined = false,
        onAction = onRetry,
        inCard = inCard,
        contentPadding = contentPadding
    )
}

@Preview(showBackground = true, name = "Empty State - Light")
@Composable
private fun StudentEmptyStateLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentEmptyState(
            title = "Chưa có dữ liệu nào",
            message = "Danh sách hiện đang trống. Hãy thử tải lại hoặc khám phá thêm nhé!",
            actionLabel = "Làm mới",
            actionIcon = Icons.Rounded.Refresh,
            onAction = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Error State - Dark")
@Composable
private fun StudentErrorStateDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            StudentErrorState(
                title = "Không thể tải dữ liệu",
                message = "Vui lòng kiểm tra kết nối mạng và thử lại.",
                onRetry = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
