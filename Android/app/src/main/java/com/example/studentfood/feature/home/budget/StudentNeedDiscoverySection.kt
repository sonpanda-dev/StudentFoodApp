package com.example.studentfood.feature.home.budget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.CategoryFilter

@Immutable
data class StudentNeedScenarioItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val lightTint: Color,
    val darkTint: Color
)

val STUDENT_NEED_SCENARIOS: List<StudentNeedScenarioItem> = listOf(
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_BUDGET_25K,
        title = "Có 25K ăn gì?",
        subtitle = "Cơm, xôi, bánh mì no bụng",
        badge = "≤ 25K",
        icon = Icons.Rounded.AccountBalanceWallet,
        lightTint = Color(0xFF047857),
        darkTint = Color(0xFF6EE7B7)
    ),
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_NEAR_CAMPUS,
        title = "Ngon gần trường",
        subtitle = "Trong 1km · Đánh giá cao",
        badge = "≤ 1km",
        icon = Icons.Rounded.LocationOn,
        lightTint = Color(0xFF0369A1),
        darkTint = Color(0xFF7DD3FC)
    ),
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_GROUP_BILL,
        title = "Đi nhóm 4 người",
        subtitle = "Lẩu, nướng, bàn rộng",
        badge = "Nhóm bạn",
        icon = Icons.Rounded.Groups,
        lightTint = Color(0xFFC2410C),
        darkTint = Color(0xFFFDBA74)
    ),
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_LATE_NIGHT,
        title = "Đồ ăn đêm",
        subtitle = "Mở sau 22h & xuyên đêm",
        badge = "Sau 22h",
        icon = Icons.Rounded.NightsStay,
        lightTint = Color(0xFF4338CA),
        darkTint = Color(0xFFA5B4FC)
    ),
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_GOOD_AND_CHEAP,
        title = "Vừa ngon vừa rẻ",
        subtitle = "Từ 4.0★ · Giá dưới 35K",
        badge = "Ngon · Rẻ",
        icon = Icons.Rounded.WorkspacePremium,
        lightTint = Color(0xFFBE123C),
        darkTint = Color(0xFFFDA4AF)
    ),
    StudentNeedScenarioItem(
        id = CategoryFilter.SCENARIO_STUDY_DEADLINE,
        title = "Chỗ ngồi học bài",
        subtitle = "Có chỗ ngồi, Wi-Fi & ĐH",
        badge = "Wi-Fi · AC",
        icon = Icons.Rounded.LaptopMac,
        lightTint = Color(0xFFB45309),
        darkTint = Color(0xFFFCD34D)
    )
)

/**
 * Khu vực "Bạn đang cần tìm quán kiểu nào?" — Linh hồn của Student Food:
 * 6 kịch bản nhu cầu sinh viên tức thì (2 cột x 3 hàng, chuẩn Material 3 + SKILL.md,
 * touch target >= 48dp, không emoji, tương phản cao Light & Dark Mode).
 */
@Composable
fun StudentNeedDiscoverySection(
    onScenarioClick: (StudentNeedScenarioItem) -> Unit,
    onOpenFullFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val isDark = StudentTheme.colors.isDark

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bạn đang cần tìm quán kiểu nào?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tìm theo túi tiền & nhu cầu sinh viên",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenFullFilterClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "6 tiêu chí",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2-column x 3-row Bento Grid (no nested LazyVerticalGrid inside Home LazyColumn!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            STUDENT_NEED_SCENARIOS.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { item ->
                        StudentNeedScenarioCard(
                            item = item,
                            isDark = isDark,
                            onClick = { onScenarioClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentNeedScenarioCard(
    item: StudentNeedScenarioItem,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isDark) item.darkTint else item.lightTint
    val badgeBg = accent.copy(alpha = if (isDark) 0.16f else 0.12f)
    val badgeBorder = accent.copy(alpha = if (isDark) 0.30f else 0.22f)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f)),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeBorder)
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowOutward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Student Need Discovery - Light")
@Composable
private fun StudentNeedDiscoveryLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            StudentNeedDiscoverySection(
                onScenarioClick = {},
                onOpenFullFilterClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Student Need Discovery - Dark")
@Composable
private fun StudentNeedDiscoveryDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            StudentNeedDiscoverySection(
                onScenarioClick = {},
                onOpenFullFilterClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
