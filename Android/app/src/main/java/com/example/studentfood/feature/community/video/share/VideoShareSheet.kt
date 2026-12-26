package com.example.studentfood.feature.community.video.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.media.video.VideoDownloadHelper
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Pure Compose BottomSheet chia sẻ / tải xuống / sao chép liên kết video ngắn.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoShareSheet(
    post: Post,
    onDismiss: () -> Unit,
    onVideoSaved: (Post) -> Unit,
    onShareExternal: (Post) -> Unit
) {
    val context = LocalContext.current

    StudentBottomSheet(onDismissRequest = onDismiss) {
        VideoShareSheetContent(
            authorName = post.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
            caption = post.content?.trim().orEmpty(),
            onDownloadClick = {
                val url = post.videoUrl
                if (!url.isNullOrBlank()) {
                    VideoDownloadHelper.saveVideoToGallery(context, url, post.displayTitle)
                    onVideoSaved(post)
                } else {
                    Toast.makeText(context, "Không tìm thấy đường dẫn video", Toast.LENGTH_SHORT).show()
                }
                onDismiss()
            },
            onCopyLinkClick = {
                val link = post.videoUrl?.takeIf { it.isNotBlank() }
                    ?: "https://Studentfood.app/video/${post.postId.orEmpty()}"
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("video_link", link))
                Toast.makeText(context, "Đã sao chép liên kết video!", Toast.LENGTH_SHORT).show()
                onDismiss()
            },
            onShareExternalClick = {
                onShareExternal(post)
                onDismiss()
            },
            onCancelClick = onDismiss
        )
    }
}

@Composable
internal fun VideoShareSheetContent(
    authorName: String,
    caption: String,
    onDownloadClick: () -> Unit,
    onCopyLinkClick: () -> Unit,
    onShareExternalClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Chia sẻ & Tải video",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "@$authorName" + if (caption.isNotBlank()) " • $caption" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(dimens.spacingL))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            VideoShareActionCircle(
                icon = Icons.Rounded.Download,
                label = "Lưu video",
                onClick = onDownloadClick
            )
            VideoShareActionCircle(
                icon = Icons.Rounded.Link,
                label = "Sao chép link",
                onClick = onCopyLinkClick
            )
            VideoShareActionCircle(
                icon = Icons.Rounded.Share,
                label = "Chia sẻ khác",
                onClick = onShareExternalClick
            )
        }

        Spacer(modifier = Modifier.height(dimens.spacingL))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        TextButton(
            onClick = onCancelClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Đóng",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VideoShareActionCircle(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Video Share Sheet - Light")
@Composable
private fun VideoShareSheetLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                VideoShareSheetContent(
                    authorName = "Thanh Thảo",
                    caption = "Review quán bún đậu 30k siêu ngon gần cổng trường",
                    onDownloadClick = {},
                    onCopyLinkClick = {},
                    onShareExternalClick = {},
                    onCancelClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Video Share Sheet - Dark")
@Composable
private fun VideoShareSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                VideoShareSheetContent(
                    authorName = "Minh Khôi",
                    caption = "Cơm tấm đêm khu Bách Khoa",
                    onDownloadClick = {},
                    onCopyLinkClick = {},
                    onShareExternalClick = {},
                    onCancelClick = {}
                )
            }
        }
    }
}
