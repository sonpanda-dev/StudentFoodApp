package com.example.studentfood.feature.home.header

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.delay

private val SEARCH_HINTS = listOf(
    "Bún đậu mắm tôm mẹt đầy đủ...",
    "Cơm tấm sườn bì chả mỡ hành...",
    "Phở bò tái lăn nóng hổi...",
    "Bánh mì pate trứng nướng giòn...",
    "Bún chả Hà Nội chuẩn vị...",
    "Cà phê muối béo ngậy...",
    "Trà sữa ô long đậm vị...",
    "Gà rán giòn sốt mắm tỏi...",
    "Gỏi cuốn tôm thịt nước chấm đậu...",
    "Bánh xèo miền Tây giòn rụm..."
)

// Chiều cao thanh tìm kiếm & nút lọc = thanh nhập tin nhắn trong AIChatScreen (42dp)
private val SEARCH_BAR_HEIGHT = 42.dp

// Gradient viền 3 màu từ bg_tag_gradient.xml & bg_gradient_border_circle.xml
private val HEADER_GRADIENT_COLORS = listOf(
    Color(0xFF00C2FF),
    Color(0xFFFF00E5),
    Color(0xFFFFCC00)
)

@Composable
fun HomeHeaderSection(
    selectedAddress: String,
    unreadNotificationCount: Int,
    onLogoClick: () -> Unit,
    onLocationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRouletteClick: () -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val headerGradientBrush = remember {
        Brush.linearGradient(colors = HEADER_GRADIENT_COLORS)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = dimens.spacingS, bottom = dimens.spacingS)
    ) {
        // Hàng 1 (giống layout_home_header_section.xml):
        // [SFood logo] [Location Pill (ic_location + marquee + ic_edit)] [ic_cart] [Notification + badge]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = dimens.spacingM, end = dimens.spacingXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Logo text SFood (@font/font_logo, 24sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(dimens.radiusS))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = dimens.spacing3xs)
            ) {
                StudentBrandLogo(fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(dimens.spacingS))

            // 2. Location bar dạng pill (bg_dot_overlay)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    .clickable(onClick = onLocationClick)
                    .padding(
                        start = dimens.spacing3xs,
                        end = dimens.spacingXs,
                        top = dimens.spacing3xs,
                        bottom = dimens.spacing3xs
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon vị trí trong vòng tròn viền gradient (bg_gradient_border_circle)
                Box(
                    modifier = Modifier
                        .size(dimens.iconM)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = dimens.borderWidthS,
                            brush = headerGradientBrush,
                            shape = CircleShape
                        )
                        .padding(dimens.spacing2xs),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = stringResource(R.string.desc_location_icon),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(dimens.spacingXs))

                // Địa chỉ 1 dòng gọn nhẹ (tránh basicMarquee redraw liên tục mỗi frame khi cuộn)
                Text(
                    text = selectedAddress.ifBlank { stringResource(R.string.waiting_location) },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(dimens.spacingXs))

                // Icon bút chỉnh sửa vị trí (ic_edit, icon_size_xs = 14dp)
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.desc_edit_location),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(dimens.iconXs)
                        .padding(dimens.borderWidthS)
                )
            }

            Spacer(modifier = Modifier.width(dimens.spacingXs))

            // 3. Nút Roulette / Cart (icon_size_xl = 34dp, ic_cart)
            Box(
                modifier = Modifier
                    .size(dimens.iconXl)
                    .clip(CircleShape)
                    .clickable(onClick = onRouletteClick)
                    .padding(dimens.spacingXs),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cart),
                    contentDescription = stringResource(R.string.roulette_title),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 4. Nút Thông báo + Badge (item_notification_badge.xml: avatar_size_s = 38dp)
            Box(
                modifier = Modifier
                    .size(dimens.avatarSizeS)
                    .clip(CircleShape)
                    .clickable(onClick = onNotificationClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_notification),
                    contentDescription = stringResource(R.string.desc_notifications),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )

                if (unreadNotificationCount > 0) {
                    val badgeLabel = if (unreadNotificationCount > 99) "99+" else unreadNotificationCount.toString()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = dimens.spacing3xs, end = dimens.spacing3xs)
                            .defaultMinSize(minWidth = dimens.iconS)
                            .height(dimens.iconS)
                            .clip(CircleShape)
                            .background(StudentTheme.colors.statusClosed)
                            .border(
                                width = dimens.borderWidthM,
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape
                            )
                            .padding(horizontal = dimens.spacing2xs),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingXs))

        // Hàng 2: [Thanh tìm kiếm viền gradient (bg_tag_gradient, 42dp)] + [Nút lọc bên phải]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(SEARCH_BAR_HEIGHT)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = dimens.borderWidthM,
                        brush = headerGradientBrush,
                        shape = CircleShape
                    )
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = dimens.spacingM),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.desc_search),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )
                Spacer(modifier = Modifier.width(dimens.spacingSm))
                TypewriterSearchHintText(
                    hints = SEARCH_HINTS,
                    fallbackHint = stringResource(R.string.search_hint),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(dimens.spacingS))

            // Nút lọc nổi gọn nhẹ (bỏ .shadow GPU layer, dùng viền mảnh outlineVariant)
            Box(
                modifier = Modifier
                    .size(SEARCH_BAR_HEIGHT)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onFilterClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.filter),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )
            }
        }
    }
}

/**
 * Đổi gợi ý tìm kiếm mượt mỗi 3.5 giây thay vì gõ từng ký tự mỗi 28-55ms
 * (giảm ~100 lần số lần recompose/layout trên Main Thread khi cuộn màn hình Home).
 */
@Composable
private fun TypewriterSearchHintText(
    hints: List<String>,
    fallbackHint: String,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableStateOf(0) }

    LaunchedEffect(hints) {
        if (hints.size <= 1) return@LaunchedEffect
        while (true) {
            delay(3500L)
            currentIndex = (currentIndex + 1) % hints.size
        }
    }

    val currentText = hints.getOrNull(currentIndex)?.takeIf { it.isNotEmpty() } ?: fallbackHint
    AnimatedContent(
        targetState = currentText,
        transitionSpec = {
            (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(260))) togetherWith
                (slideOutVertically(tween(200)) { -it / 2 } + fadeOut(tween(200)))
        },
        label = "search_hint_switcher",
        modifier = modifier
    ) { hintText ->
        Text(
            text = hintText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Home Header - Light")
@Composable
private fun HomeHeaderLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            HomeHeaderSection(
                selectedAddress = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy, Hà Nội",
                unreadNotificationCount = 12,
                onLogoClick = {},
                onLocationClick = {},
                onSearchClick = {},
                onFilterClick = {},
                onNotificationClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Home Header - Dark")
@Composable
private fun HomeHeaderDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            HomeHeaderSection(
                selectedAddress = "ĐH Bách Khoa Hà Nội, Hai Bà Trưng",
                unreadNotificationCount = 120,
                onLogoClick = {},
                onLocationClick = {},
                onSearchClick = {},
                onFilterClick = {},
                onNotificationClick = {}
            )
        }
    }
}