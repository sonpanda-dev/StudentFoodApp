package com.example.studentfood.feature.place.place_detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.Promotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Bảng tin Ưu đãi / Deal tại quán trong màn hình Chi tiết quán:
 * - Hiển thị các ưu đãi thực tế (thẻ SV, đi nhóm, happy hour, check-in tặng món...).
 * - Cho sinh viên Lưu để nhớ đi ăn, Chia sẻ rủ bạn, và Xác nhận "Còn áp dụng" / "Đã hết".
 */
@Composable
fun PlaceDealsBulletinCard(
    deals: List<Promotion>,
    onToggleSave: (Promotion) -> Unit,
    onVoteStillValid: (Promotion) -> Unit,
    onVoteExpired: (Promotion) -> Unit,
    onShareDeal: (Promotion) -> Unit,
    onContributeDealClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (deals.isNotEmpty()) "Ưu đãi tại quán (${deals.size})" else "Ưu đãi tại quán",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = studentColors.brandSoftContainer,
                    modifier = Modifier.clickable(onClick = onContributeDealClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = studentColors.brandText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Chia sẻ ưu đãi",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = studentColors.brandText
                        )
                    }
                }
            }

            if (deals.isEmpty()) {
                Text(
                    text = "Chưa có ưu đãi nào được đăng cho quán này. Bạn biết quán đang có khuyến mãi cho sinh viên? Chia sẻ ngay để mọi người cùng biết nhé!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                deals.forEach { deal ->
                    PlaceDealItemCard(
                        deal = deal,
                        dateFormat = dateFormat,
                        onToggleSave = { onToggleSave(deal) },
                        onVoteStillValid = { onVoteStillValid(deal) },
                        onVoteExpired = { onVoteExpired(deal) },
                        onShare = { onShareDeal(deal) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceDealItemCard(
    deal: Promotion,
    dateFormat: SimpleDateFormat,
    onToggleSave: () -> Unit,
    onVoteStillValid: () -> Unit,
    onVoteExpired: () -> Unit,
    onShare: () -> Unit
) {
    val studentColors = StudentTheme.colors
    val votedValid = "STILL_VALID".equals(deal.myVote, ignoreCase = true)
    val votedExpired = "EXPIRED".equals(deal.myVote, ignoreCase = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Badge + Creator + Bookmark/Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = deal.resolvedBadge(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                val sourceLabel = when (deal.createdByRole?.uppercase(Locale.ROOT)) {
                    "OWNER", "ADMIN" -> "Chủ quán đăng"
                    "STUDENT" -> "Cộng đồng chia sẻ"
                    else -> null
                }
                if (sourceLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = studentColors.brandSoftContainer
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = studentColors.brandText,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (deal.isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (deal.isSaved) "Bỏ lưu ưu đãi" else "Lưu ưu đãi",
                        tint = if (deal.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Chia sẻ ưu đãi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Tiêu đề ưu đãi
            Text(
                text = deal.title.orEmpty(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Điều kiện / Mô tả
            val detailText = listOfNotNull(
                deal.conditionText?.takeIf { it.isNotBlank() },
                deal.description?.takeIf { it.isNotBlank() && it != deal.conditionText }
            ).joinToString(" • ")
            if (detailText.isNotBlank()) {
                Text(
                    text = detailText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Thời hạn
            val expiryLabel = if (deal.endDate > 0L) {
                "HSD: ${dateFormat.format(Date(deal.endDate))}"
            } else {
                "Đang áp dụng tại quán"
            }
            Text(
                text = expiryLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = studentColors.brandText
            )

            // Hàng bình chọn xác nhận cộng đồng: "Còn áp dụng 👍" / "Đã hết 👎"
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (votedValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (votedValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.clickable(onClick = onVoteStillValid)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = null,
                            tint = if (votedValid) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (deal.confirmCount > 0) "Còn áp dụng (${deal.confirmCount})" else "Còn áp dụng",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (votedValid) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (votedExpired) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (votedExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.clickable(onClick = onVoteExpired)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbDown,
                            contentDescription = null,
                            tint = if (votedExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (deal.reportExpiredCount > 0) "Đã hết (${deal.reportExpiredCount})" else "Đã hết",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (votedExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog cho phép sinh viên / chủ quán chia sẻ nhanh một ưu đãi thực tế đang có tại quán.
 */
@Composable
fun ContributeDealDialog(
    placeName: String,
    onDismiss: () -> Unit,
    onSubmit: (title: String, dealTag: String?, conditionText: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dealTag by remember { mutableStateOf("") }
    var conditionText by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Chia sẻ ưu đãi tại quán",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Giúp sinh viên khác biết các deal đang áp dụng tại $placeName.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StudentTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = "Ưu đãi là gì? * (VD: Thẻ SV giảm 10%)",
                    errorText = titleError
                )
                StudentTextField(
                    value = dealTag,
                    onValueChange = { dealTag = it },
                    label = "Nhãn ngắn (VD: Giảm 10% SV, Tặng trà đá)"
                )
                StudentTextField(
                    value = conditionText,
                    onValueChange = { conditionText = it },
                    label = "Điều kiện / Khung giờ (VD: 14h–17h, nhóm 4 người)"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clean = title.trim()
                    if (clean.isEmpty()) {
                        titleError = "Vui lòng nhập nội dung ưu đãi"
                    } else {
                        onSubmit(clean, dealTag.trim().ifEmpty { null }, conditionText.trim().ifEmpty { null })
                    }
                }
            ) {
                Text("Đăng ưu đãi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
