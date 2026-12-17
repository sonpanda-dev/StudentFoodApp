package com.example.studentfood.feature.home.common.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun rememberHomeShimmerBrush(): Brush {
    val base = StudentTheme.colors.shimmerBase
    val highlight = StudentTheme.colors.shimmerHighlight
    val transition = rememberInfiniteTransition(label = "home_shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translate - 300f, 0f),
        end = Offset(translate, 0f),
        tileMode = TileMode.Repeated
    )
}

@Composable
fun HomeShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(StudentTheme.dimens.radiusM),
    brush: Brush? = null
) {
    val resolvedBrush = brush ?: rememberHomeShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(resolvedBrush)
    )
}

@Composable
fun HomeBannerShimmer(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    HomeShimmerBox(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL)
            .height(172.dp),
        shape = RoundedCornerShape(dimens.radiusXl),
        brush = brush
    )
}

@Composable
fun HomeCategoryShimmer(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(5) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        HomeShimmerBox(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            brush = brush
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        HomeShimmerBox(
                            modifier = Modifier
                                .width(48.dp)
                                .height(10.dp),
                            shape = RoundedCornerShape(4.dp),
                            brush = brush
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomePlaceHorizontalShimmer(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = dimens.spacingL),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingM),
        userScrollEnabled = false
    ) {
        items(3) {
            Column(modifier = Modifier.width(172.dp)) {
                HomeShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp),
                    shape = RoundedCornerShape(20.dp),
                    brush = brush
                )
                Spacer(modifier = Modifier.height(dimens.spacingS))
                HomeShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp),
                    brush = brush
                )
                Spacer(modifier = Modifier.height(dimens.spacingXs))
                HomeShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(12.dp),
                    brush = brush
                )
            }
        }
    }
}

@Composable
fun HomePlaceVerticalShimmer(
    count: Int = 3,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeShimmerBox(
                    modifier = Modifier.size(84.dp),
                    shape = RoundedCornerShape(14.dp),
                    brush = brush
                )
                Spacer(modifier = Modifier.width(dimens.spacingM))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    HomeShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(14.dp),
                        brush = brush
                    )
                    HomeShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .height(12.dp),
                        brush = brush
                    )
                    HomeShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(12.dp),
                        brush = brush
                    )
                }
            }
        }
    }
}

@Composable
fun HomeFilterChipShimmer(
    count: Int = 5,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
    ) {
        repeat(count) { index ->
            HomeShimmerBox(
                modifier = Modifier
                    .height(34.dp)
                    .width(if (index % 3 == 0) 72.dp else 56.dp),
                shape = CircleShape,
                brush = brush
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Home Shimmers - Light")
@Composable
private fun HomeShimmersLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HomeBannerShimmer()
                HomeCategoryShimmer()
                HomePlaceVerticalShimmer(count = 2)
            }
        }
    }
}

@Preview(showBackground = true, name = "Home Shimmers - Dark")
@Composable
private fun HomeShimmersDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HomeBannerShimmer()
                HomePlaceHorizontalShimmer()
            }
        }
    }
}
