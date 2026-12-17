package com.example.studentfood.feature.auth.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.common.OnboardingItem
import com.example.studentfood.domain.model.common.OnboardingItem.ShowcaseType
import kotlinx.coroutines.launch

/**
 * Stateful Route kết nối [OnboardingViewModel] và callback điều hướng.
 */
@Composable
fun OnboardingRoute(
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                OnboardingEvent.Completed,
                OnboardingEvent.Skipped -> onComplete()
            }
        }
    }

    OnboardingScreen(
        uiState = uiState,
        onPageChanged = viewModel::setCurrentPage,
        onSkip = viewModel::skipOnboarding,
        onFinish = viewModel::completeOnboarding
    )
}

/**
 * Stateless UI của màn hình Onboarding.
 */
@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onPageChanged: (Int) -> Unit,
    onSkip: () -> Unit,
    onFinish: () -> Unit
) {
    val items = uiState.items
    if (items.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Đang tải...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    OnboardingContent(
        items = items,
        onPageChanged = onPageChanged,
        onSkip = onSkip,
        onFinish = onFinish
    )
}

@Composable
private fun OnboardingContent(
    items: List<OnboardingItem>,
    onPageChanged: (Int) -> Unit,
    onSkip: () -> Unit,
    onFinish: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val pagerState = rememberPagerState(pageCount = { items.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == items.size - 1

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle ambient top glow matching bg_onboarding_ambient_glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar: Brand Logo + Name + Skip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimens.spacingXl,
                            vertical = dimens.spacingS
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.width(dimens.spacingS))
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = FontFamily(Font(R.font.font_logo)),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    AnimatedVisibility(
                        visible = !isLastPage,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        TextButton(onClick = onSkip) {
                            Text(
                                text = stringResource(R.string.onboarding_skip),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    OnboardingPage(item = items[page])
                }

                // Bottom Bar: Animated pill indicators + Primary CTA button
                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingXl,
                            end = dimens.spacingXl,
                            top = dimens.spacingS,
                            bottom = dimens.spacingXl
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(items.size) { index ->
                            val selected = pagerState.currentPage == index
                            val width by animateDpAsState(
                                targetValue = if (selected) 28.dp else 8.dp,
                                animationSpec = tween(durationMillis = 250),
                                label = "indicator_width"
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = width, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingL))

                    Button(
                        onClick = {
                            if (isLastPage) {
                                onFinish()
                            } else {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(dimens.radiusXl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = if (isLastPage) {
                                stringResource(R.string.onboarding_start)
                            } else {
                                stringResource(R.string.onboarding_next)
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingS))
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            modifier = Modifier.size(dimens.iconM)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(item: OnboardingItem) {
    val dimens = StudentTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.spacingXl, vertical = dimens.spacingS),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rich showcase illustration matching XML stages
            when (item.showcaseType) {
                ShowcaseType.DISCOVER -> DiscoverShowcaseStage()
                ShowcaseType.COMMUNITY -> CommunityShowcaseStage()
                ShowcaseType.REWARDS -> RewardsShowcaseStage()
            }

            Spacer(modifier = Modifier.height(dimens.spacingL))

            // Eyebrow badge
            if (item.eyebrow.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = dimens.spacingM,
                            vertical = dimens.spacingXs
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(item.eyebrowIconRes),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingXs))
                        Text(
                            text = item.eyebrow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingM))

            // Main Title
            Text(
                text = item.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                lineHeight = 31.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimens.spacingSm))

            // Description
            Text(
                text = item.description,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingXs)
            )

            // Highlight Chips
            if (item.highlightPrimary.isNotEmpty() || item.highlightSecondary.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingL))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.highlightPrimary.isNotEmpty()) {
                        HighlightPillChip(text = item.highlightPrimary)
                    }
                    if (item.highlightSecondary.isNotEmpty()) {
                        HighlightPillChip(text = item.highlightSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightPillChip(text: String) {
    val dimens = StudentTheme.dimens
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = dimens.spacingM, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_circle),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(dimens.spacingXs))
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ==================== SHOWCASE STAGE 1: DISCOVER ====================

@Composable
private fun DiscoverShowcaseStage() {
    val dimens = StudentTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(268.dp),
        contentAlignment = Alignment.Center
    ) {
        // Stage backdrop surface
        Box(
            modifier = Modifier
                .size(width = 260.dp, height = 220.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )

        // Decorative bamboo accent ring (top-start)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 28.dp, top = 16.dp)
                .size(76.dp)
                .alpha(0.18f)
                .border(8.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
        )

        // Main mini restaurant card
        Surface(
            modifier = Modifier.width(260.dp),
            shape = RoundedCornerShape(dimens.radiusXl),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_banner1),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x99000000))
                                )
                            )
                    )
                    // Open badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(dimens.spacingSm),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_card1_status),
                            color = MaterialTheme.colorScheme.onTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = dimens.spacingS, vertical = 3.dp)
                        )
                    }
                    // Distance badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(dimens.spacingSm),
                        shape = CircleShape,
                        color = Color(0xB3000000)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = dimens.spacingS, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_location),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.onboarding_card1_distance),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(dimens.spacingM)) {
                    Text(
                        text = stringResource(R.string.onboarding_card1_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.onboarding_card1_rating),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.onboarding_card1_price),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(
                                    horizontal = dimens.spacingS,
                                    vertical = 3.dp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Top-end floating badge
        FloatingStagePill(
            text = stringResource(R.string.onboarding_card1_float_top),
            iconRes = R.drawable.ic_food_milk_tea,
            iconTint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 6.dp)
        )

        // Bottom-start floating badge
        FloatingStagePill(
            text = stringResource(R.string.onboarding_card1_float_bottom),
            iconRes = R.drawable.ic_school,
            iconTint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 10.dp)
        )
    }
}

// ==================== SHOWCASE STAGE 2: COMMUNITY ====================

@Composable
private fun CommunityShowcaseStage() {
    val dimens = StudentTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(268.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 260.dp, height = 220.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 28.dp, bottom = 16.dp)
                .size(76.dp)
                .alpha(0.18f)
                .border(8.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
        )

        // Main community review card
        Surface(
            modifier = Modifier.width(260.dp),
            shape = RoundedCornerShape(dimens.radiusXl),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(dimens.spacingM)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_avt3),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingSm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.onboarding_card2_author),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.onboarding_card2_verified),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingSm))

                Text(
                    text = stringResource(R.string.onboarding_card2_quote),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(dimens.spacingSm))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_banner4),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(dimens.radiusM))
                    )
                    Image(
                        painter = painterResource(R.drawable.img_banner6),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(dimens.radiusM))
                    )
                }

                Spacer(modifier = Modifier.height(dimens.spacingSm))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_like_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.onboarding_card2_likes),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingM))
                    Icon(
                        painter = painterResource(R.drawable.ic_comment),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.onboarding_card2_comments),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Top-end floating student avatars pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 6.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = dimens.spacingSm, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.width(46.dp).height(20.dp)) {
                    listOf(
                        R.drawable.ic_avt1 to 0.dp,
                        R.drawable.ic_avt2 to 13.dp,
                        R.drawable.ic_avt5 to 26.dp
                    ).forEach { (resId, offsetX) ->
                        Image(
                            painter = painterResource(resId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .offset(x = offsetX)
                                .size(20.dp)
                                .clip(CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(dimens.spacingXs))
                Text(
                    text = stringResource(R.string.onboarding_card2_float_top),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Bottom-start floating badge
        FloatingStagePill(
            text = stringResource(R.string.onboarding_card2_float_bottom),
            iconRes = R.drawable.ic_star,
            iconTint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 8.dp)
        )
    }
}

// ==================== SHOWCASE STAGE 3: REWARDS ====================

@Composable
private fun RewardsShowcaseStage() {
    val dimens = StudentTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(268.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 260.dp, height = 220.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 14.dp)
                .size(84.dp)
                .alpha(0.20f)
                .border(8.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
        )

        // Student Pass membership card
        Surface(
            modifier = Modifier.width(260.dp),
            shape = RoundedCornerShape(dimens.radiusXl),
            color = MaterialTheme.colorScheme.secondary,
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(dimens.spacingL)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.width(dimens.spacingS))
                    Text(
                        text = stringResource(R.string.onboarding_card3_brand),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_card3_badge),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(horizontal = dimens.spacingS, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingL))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_card3_discount),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingSm))
                    Text(
                        text = stringResource(R.string.onboarding_card3_offer),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(dimens.spacing2xs))

                Text(
                    text = stringResource(R.string.onboarding_card3_suboffer),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(dimens.spacingM))

                HorizontalDivider(
                    thickness = dimens.dividerHeight,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                )

                Spacer(modifier = Modifier.height(dimens.spacingSm))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_promo),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingXs))
                    Text(
                        text = stringResource(R.string.onboarding_card3_footer),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Top-end floating reward points badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 6.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.tertiary),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = dimens.spacingM, vertical = dimens.spacingXs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(dimens.spacingXs))
                Text(
                    text = stringResource(R.string.onboarding_card3_float_top),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        // Bottom-start floating badge
        FloatingStagePill(
            text = stringResource(R.string.onboarding_card3_float_bottom),
            iconRes = R.drawable.ic_badge_student,
            iconTint = Color.Unspecified,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 10.dp)
        )
    }
}

@Composable
private fun FloatingStagePill(
    text: String,
    iconRes: Int,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = dimens.spacingM, vertical = dimens.spacingXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(dimens.spacingXs))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun createMockOnboardingItems(): List<OnboardingItem> = listOf(
    OnboardingItem(
        ShowcaseType.DISCOVER,
        "Khám phá quanh trường",
        R.drawable.ic_location,
        "Khám phá ẩm thực",
        "Tìm kiếm những món ăn ngon nhất quanh khu vực trường học của bạn.",
        R.drawable.ic_search,
        "Bản đồ trực quan",
        "Giá sinh viên rõ ràng"
    ),
    OnboardingItem(
        ShowcaseType.COMMUNITY,
        "Review thật • Chất sinh viên",
        R.drawable.ic_community,
        "Cộng đồng sinh viên",
        "Chia sẻ đánh giá và kinh nghiệm ăn uống cùng bạn bè.",
        R.drawable.ic_check_circle,
        "Review xác thực GPS",
        "Hội bạn cùng gu"
    ),
    OnboardingItem(
        ShowcaseType.REWARDS,
        "Đặc quyền thẻ sinh viên",
        R.drawable.ic_promo,
        "Ưu đãi đặc quyền",
        "Nhận voucher và khuyến mãi dành riêng cho sinh viên.",
        R.drawable.ic_promo,
        "Voucher độc quyền",
        "Check-in tích điểm"
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Onboarding - Page 1 (Light)")
@Composable
private fun OnboardingLightPreview() {
    StudentTheme(darkTheme = false) {
        OnboardingContent(
            items = createMockOnboardingItems(),
            onPageChanged = {},
            onSkip = {},
            onFinish = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Onboarding - Page 2 (Community)")
@Composable
private fun OnboardingPage2Preview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            OnboardingPage(item = createMockOnboardingItems()[1])
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Onboarding - Page 3 (Rewards)")
@Composable
private fun OnboardingPage3Preview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            OnboardingPage(item = createMockOnboardingItems()[2])
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Onboarding - Dark")
@Composable
private fun OnboardingDarkPreview() {
    StudentTheme(darkTheme = true) {
        OnboardingContent(
            items = createMockOnboardingItems(),
            onPageChanged = {},
            onSkip = {},
            onFinish = {}
        )
    }
}
