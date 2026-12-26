package com.example.studentfood.feature.profile.points

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.asFlow
import com.example.studentfood.core.ui.components.StudentEmptyState
import com.example.studentfood.core.ui.components.StudentTopBar
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.common.components.HomeShimmerBox
import com.example.studentfood.feature.home.common.components.rememberHomeShimmerBrush
import com.example.studentfood.feature.profile.ProfileViewModel

@Composable
fun PointsTitlesRoute(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val summary by remember(viewModel) { viewModel.getPointsSummary().asFlow() }
        .collectAsState(initial = viewModel.getPointsSummary().value)
    val isLoading by remember(viewModel) { viewModel.getPointsLoading().asFlow() }
        .collectAsState(initial = viewModel.getPointsLoading().value == true)
    val equippingTitleId by remember(viewModel) { viewModel.getEquippingTitleId().asFlow() }
        .collectAsState(initial = null)
    val toastMsg by remember(viewModel) { viewModel.getToastMessage().asFlow() }
        .collectAsState(initial = null)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    LaunchedEffect(Unit) {
        viewModel.loadPointsSummary()
    }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    PointsTitlesScreen(
        summary = summary,
        isLoading = isLoading == true && summary == null,
        equippingTitleId = equippingTitleId,
        onBackClick = onNavigateBack,
        onEquipTitle = { titleId -> viewModel.equipTitle(titleId) }
    )
}

@Composable
fun PointsTitlesScreen(
    summary: StudentPointsSummaryUi?,
    isLoading: Boolean,
    equippingTitleId: String?,
    onBackClick: () -> Unit,
    onEquipTitle: (String) -> Unit
) {
    val dimens = StudentTheme.dimens
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            StudentTopBar(
                title = "Điểm & Danh hiệu",
                showBack = true,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (isLoading || summary == null) {
            PointsTitlesShimmer(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            val activeTitle = summary.currentTitle
            val activeColor = parseBadgeHexColor(
                activeTitle?.badgeColorHex,
                MaterialTheme.colorScheme.primary
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = dimens.spacingL,
                    end = dimens.spacingL,
                    top = dimens.spacingM,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Points & Current Title Card
                item(key = "hero_points") {
                    PointsHeroCard(
                        summary = summary,
                        accentColor = activeColor
                    )
                }

                // 2. Tabs: Danh hiệu | Lịch sử điểm
                item(key = "points_tabs") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.primary,
                            indicator = { tabPositions ->
                                if (selectedTab < tabPositions.size) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier
                                            .tabIndicatorOffset(tabPositions[selectedTab])
                                            .clip(CircleShape),
                                        height = 2.5.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            divider = {}
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = {
                                    Text(
                                        text = "Danh hiệu (${summary.titles.count { it.unlocked }}/${summary.titles.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = {
                                    Text(
                                        text = "Lịch sử điểm",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // Danh sách danh hiệu từ DB
                    items(
                        items = summary.titles,
                        key = { it.titleId }
                    ) { title ->
                        PointTitleItemCard(
                            title = title,
                            isEquipping = equippingTitleId == title.titleId,
                            onEquipClick = { onEquipTitle(title.titleId) }
                        )
                    }

                    // Hướng dẫn cách tích điểm nhanh
                    if (summary.earnRules.isNotEmpty()) {
                        item(key = "earn_rules") {
                            PointsEarnRulesCard(rules = summary.earnRules)
                        }
                    }
                } else {
                    if (summary.recentTransactions.isEmpty()) {
                        item(key = "tx_empty") {
                            StudentEmptyState(
                                title = "Chưa có lịch sử điểm thưởng",
                                message = "Hãy ghim quán vỉa hè, viết review hoặc check-in để nhận những điểm thưởng đầu tiên!",
                                icon = Icons.Rounded.History
                            )
                        }
                    } else {
                        items(
                            items = summary.recentTransactions,
                            key = { it.transactionId.ifBlank { "${it.createdAt}_${it.pointsDelta}" } }
                        ) { tx ->
                            PointTransactionCard(tx = tx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointsHeroCard(
    summary: StudentPointsSummaryUi,
    accentColor: Color
) {
    val dimens = StudentTheme.dimens
    val activeTitle = summary.currentTitle
    val gradient = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.92f),
            accentColor.copy(alpha = 0.72f)
        )
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = resolvePointTitleIcon(activeTitle?.badgeIcon),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DANH HIỆU ĐANG ĐEO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = activeTitle?.name ?: summary.reviewerBadge,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Điểm hiện tại + Số bài đánh giá
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = "Tổng điểm tích lũy",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${summary.rewardPoints} điểm",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = "Đóng góp đánh giá",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${summary.totalReviews} bài",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                // Thanh tiến độ lên danh hiệu tiếp theo
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val nextLabel = if (summary.nextTitle != null) {
                            "Tiếp theo: ${summary.nextTitle.name}"
                        } else {
                            "Bạn đã đạt danh hiệu cao nhất!"
                        }
                        Text(
                            text = nextLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        if (summary.nextTitle != null) {
                            Text(
                                text = "Còn ${summary.pointsToNextTitle}đ",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { summary.progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.28f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun PointTitleItemCard(
    title: PointTitleUi,
    isEquipping: Boolean,
    onEquipClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val badgeColor = parseBadgeHexColor(title.badgeColorHex, MaterialTheme.colorScheme.primary)
    val contentAlpha = if (title.unlocked) 1f else 0.58f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (title.isEquipped) 1.6.dp else dimens.borderWidthS,
            color = if (title.isEquipped) badgeColor else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(contentAlpha)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeColor.copy(alpha = if (title.unlocked) 0.16f else 0.1f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (title.unlocked) {
                            resolvePointTitleIcon(title.badgeIcon)
                        } else {
                            Icons.Rounded.Lock
                        },
                        contentDescription = null,
                        tint = if (title.unlocked) badgeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = CircleShape,
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${title.minPoints}đ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (title.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = title.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!title.unlocked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cần thêm ${title.pointsRemaining} điểm để mở khóa",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                title.isEquipped -> {
                    Surface(
                        shape = CircleShape,
                        color = badgeColor.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Đang đeo",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = badgeColor
                            )
                        }
                    }
                }
                title.unlocked -> {
                    Button(
                        onClick = onEquipClick,
                        enabled = !isEquipping,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = badgeColor,
                            contentColor = Color.White
                        )
                    ) {
                        if (isEquipping) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Đeo",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointsEarnRulesCard(rules: List<PointEarnRuleUi>) {
    val dimens = StudentTheme.dimens
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cách tích điểm nhanh",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            rules.forEachIndexed { idx, rule ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = rule.action,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "+${rule.points}đ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (idx < rules.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PointTransactionCard(tx: PointTransactionUi) {
    val dimens = StudentTheme.dimens
    val isPositive = tx.pointsDelta >= 0
    val deltaColor = if (isPositive) StudentTheme.colors.statusOpen else MaterialTheme.colorScheme.error
    val deltaBg = if (isPositive) {
        StudentTheme.colors.statusOpenContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = deltaBg,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = deltaColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${tx.createdAt} • Số dư: ${tx.balanceAfter}đ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = deltaBg
            ) {
                Text(
                    text = if (isPositive) "+${tx.pointsDelta}đ" else "${tx.pointsDelta}đ",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = deltaColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PointsTitlesShimmer(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    Column(
        modifier = modifier.padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HomeShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp),
            shape = RoundedCornerShape(22.dp),
            brush = brush
        )
        HomeShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(16.dp),
            brush = brush
        )
        repeat(4) {
            HomeShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                shape = RoundedCornerShape(18.dp),
                brush = brush
            )
        }
    }
}
