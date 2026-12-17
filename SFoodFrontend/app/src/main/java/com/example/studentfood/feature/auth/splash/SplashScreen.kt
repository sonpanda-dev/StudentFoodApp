package com.example.studentfood.feature.auth.splash

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.user.User
import kotlinx.coroutines.delay

/**
 * Stateful Route kết nối [SplashViewModel] và callback điều hướng.
 */
@Composable
fun SplashRoute(
    viewModel: SplashViewModel,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToSavedLogin: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMainByRole: (User.Role?) -> Unit
) {
    var animationStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animationStarted = true
        viewModel.startSplashCheck()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SplashEvent.NavigateToOnboarding -> onNavigateToOnboarding()
                SplashEvent.NavigateToSavedLogin -> onNavigateToSavedLogin()
                SplashEvent.NavigateToLogin -> onNavigateToLogin()
                is SplashEvent.NavigateToMain -> onNavigateToMainByRole(event.role)
            }
        }
    }

    SplashScreen(animationStarted = animationStarted)
}

private data class FloatingFoodOrb(
    @DrawableRes val iconRes: Int,
    val xFraction: Float,
    val yFraction: Float,
    val size: Dp,
    val delayMs: Int,
    val driftDp: Float,
    val rotationDeg: Float
)

private val FLOATING_FOOD_ORBS = listOf(
    FloatingFoodOrb(R.drawable.ic_food_noodle, 0.12f, 0.12f, 44.dp, 160, 6f, -10f),
    FloatingFoodOrb(R.drawable.ic_food_milk_tea, 0.88f, 0.14f, 42.dp, 240, -5f, 12f),
    FloatingFoodOrb(R.drawable.ic_food_rice, 0.08f, 0.28f, 36.dp, 320, 4f, -6f),
    FloatingFoodOrb(R.drawable.ic_food_coffee, 0.92f, 0.29f, 38.dp, 280, -5f, 8f),
    FloatingFoodOrb(R.drawable.ic_food_pizza, 0.12f, 0.78f, 40.dp, 380, -5f, 11f),
    FloatingFoodOrb(R.drawable.ic_food_hotpot, 0.88f, 0.77f, 42.dp, 340, 5f, -9f)
)

/**
 * Stateless UI của màn hình Splash cao cấp — đồng bộ thương hiệu SFood, hỗ trợ Light & Dark.
 */
@Composable
fun SplashScreen(animationStarted: Boolean) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val isDark = studentColors.isDark

    val colorScheme = MaterialTheme.colorScheme
    val bgColors = remember(isDark, colorScheme.background, studentColors.brandSoftContainer) {
        if (isDark) {
            listOf(
                colorScheme.background,
                colorScheme.surface,
                studentColors.brandSoftContainer.copy(alpha = 0.28f)
            )
        } else {
            listOf(
                studentColors.brandSoftContainer.copy(alpha = 0.55f),
                colorScheme.background,
                studentColors.brandSoftContainer.copy(alpha = 0.7f)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
    ) {
        // 1. Nền ánh sáng ambient nhiều lớp (Canvas GPU thuần, không overdraw)
        SplashAmbientOrbs(isDark = isDark)

        // 2. Chòm icon ẩm thực sinh viên nổi nhẹ xung quanh
        FloatingFoodConstellation(
            animationStarted = animationStarted,
            isDark = isDark
        )

        // 3. Nội dung thương hiệu trung tâm + thanh tiến trình & version đáy màn hình
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacing3xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BrandWordmarkBlock(animationStarted = animationStarted)

                Spacer(modifier = Modifier.height(14.dp))

                SloganAndBadgeBlock(
                    animationStarted = animationStarted,
                    isDark = isDark
                )
            }

            SplashFooterBlock(
                animationStarted = animationStarted,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp)
            )
        }
    }
}

@Composable
private fun SplashAmbientOrbs(isDark: Boolean) {
    val accent = StudentTheme.colors.brandAccent
    val accentLight = StudentTheme.colors.brandAccentLight
    val warmGlow = if (isDark) StudentTheme.colors.brandAccentDark else StudentTheme.colors.brandSoftContainer

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Vầng sáng xanh lục góc trên trái
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentLight.copy(alpha = if (isDark) 0.22f else 0.20f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.18f, size.height * 0.14f),
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.18f, size.height * 0.14f)
        )

        // Hào quang dịu ngay sau logo trung tâm
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = if (isDark) 0.20f else 0.14f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.50f, size.height * 0.43f),
                radius = size.width * 0.62f
            ),
            radius = size.width * 0.62f,
            center = Offset(size.width * 0.50f, size.height * 0.43f)
        )

        // Điểm nhấn ấm góc dưới phải tạo cảm giác ẩm thực ấm cúng
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    warmGlow.copy(alpha = if (isDark) 0.22f else 0.34f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.88f, size.height * 0.84f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.88f, size.height * 0.84f)
        )
    }
}

@android.annotation.SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun FloatingFoodConstellation(
    animationStarted: Boolean,
    isDark: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_float_orbs")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift"
    )

    val containerColor = if (isDark) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
    } else {
        Color.White.copy(alpha = 0.78f)
    }
    val borderColor = StudentTheme.colors.brandAccent.copy(alpha = if (isDark) 0.22f else 0.16f)
    val iconTint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.85f else 0.75f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val totalWidth = maxWidth
        val totalHeight = maxHeight

        FLOATING_FOOD_ORBS.forEach { orb ->
            val popScale = remember { Animatable(0f) }
            LaunchedEffect(animationStarted) {
                if (animationStarted) {
                    delay(orb.delayMs.toLong())
                    popScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset(
                        x = totalWidth * orb.xFraction - orb.size / 2,
                        y = totalHeight * orb.yFraction - orb.size / 2
                    )
                    .size(orb.size)
                    .graphicsLayer {
                        val s = popScale.value
                        scaleX = s
                        scaleY = s
                        alpha = s * (if (isDark) 0.78f else 0.88f)
                        translationY = (orb.driftDp * driftPhase).dp.toPx()
                        rotationZ = orb.rotationDeg
                    }
                    .clip(CircleShape)
                    .background(containerColor)
                    .border(1.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(orb.iconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(iconTint),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(orb.size * 0.50f)
                )
            }
        }
    }
}

@Composable
private fun BrandWordmarkBlock(animationStarted: Boolean) {
    val alpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 550, delayMillis = 220, easing = FastOutSlowInEasing),
        label = "wordmark_alpha"
    )
    val translationYDp by animateFloatAsState(
        targetValue = if (animationStarted) 0f else 22f,
        animationSpec = tween(durationMillis = 600, delayMillis = 220, easing = FastOutSlowInEasing),
        label = "wordmark_offset"
    )
    val swooshProgress by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 650, delayMillis = 420, easing = FastOutSlowInEasing),
        label = "swoosh_draw"
    )
    val studentColors = StudentTheme.colors

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = translationYDp.dp.toPx()
        }
    ) {
        StudentBrandLogo(fontSize = 44.sp)

        Spacer(modifier = Modifier.height(2.dp))

        // Nét cong thương hiệu tự vẽ từ trái sang phải
        Canvas(
            modifier = Modifier
                .width(124.dp)
                .height(10.dp)
        ) {
            if (swooshProgress <= 0.01f) return@Canvas
            val fullPath = Path().apply {
                moveTo(0f, size.height * 0.82f)
                quadraticTo(
                    size.width * 0.48f,
                    0f,
                    size.width,
                    size.height * 0.42f
                )
            }
            val partialPath = Path()
            val measure = PathMeasure().apply { setPath(fullPath, false) }
            measure.getSegment(0f, measure.length * swooshProgress, partialPath, true)

            drawPath(
                path = partialPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        studentColors.brandAccentLight,
                        studentColors.brandAccent,
                        studentColors.brandAccent.copy(alpha = 0.25f)
                    )
                ),
                style = Stroke(
                    width = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Composable
private fun SloganAndBadgeBlock(
    animationStarted: Boolean,
    isDark: Boolean
) {
    val alpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 550, delayMillis = 480, easing = FastOutSlowInEasing),
        label = "slogan_alpha"
    )
    val offsetYDp by animateFloatAsState(
        targetValue = if (animationStarted) 0f else 14f,
        animationSpec = tween(durationMillis = 550, delayMillis = 480, easing = FastOutSlowInEasing),
        label = "slogan_offset"
    )
    val studentColors = StudentTheme.colors

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetYDp.dp.toPx()
        }
    ) {
        Text(
            text = stringResource(R.string.slogan),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = CircleShape,
            color = if (isDark) {
                studentColors.brandSoftContainer.copy(alpha = 0.65f)
            } else {
                studentColors.brandSoftContainer
            },
            border = BorderStroke(1.dp, studentColors.brandAccent.copy(alpha = 0.24f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = studentColors.brandAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Khám phá món ngon quanh trường",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = studentColors.brandText
                )
            }
        }
    }
}

@Composable
private fun SplashFooterBlock(
    animationStarted: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 500, delayMillis = 550),
        label = "footer_alpha"
    )
    val studentColors = StudentTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "splash_loader")
    val glide by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loader_glide"
    )

    val trackWidth = 112.dp
    val thumbWidth = 42.dp

    Column(
        modifier = modifier.graphicsLayer { this.alpha = alpha },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(4.dp)
                .clip(CircleShape)
                .background(studentColors.brandSoftContainer)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = (trackWidth - thumbWidth).toPx() * glide
                    }
                    .width(thumbWidth)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                studentColors.brandAccentLight,
                                studentColors.brandAccent,
                                studentColors.brandAccentDark
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "${stringResource(R.string.app_name)} • ${stringResource(R.string.version)}",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.4.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Splash - Light")
@Composable
private fun SplashScreenPreview() {
    StudentTheme(darkTheme = false) {
        SplashScreen(animationStarted = true)
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Splash - Dark")
@Composable
private fun SplashScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        SplashScreen(animationStarted = true)
    }
}
