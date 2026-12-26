package com.example.studentfood.core.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class StudentDimens(
    // Spacing / Margin / Padding
    val spacingNone: Dp = 0.dp,
    val spacing3xs: Dp = 2.dp,
    val spacing2xs: Dp = 4.dp,
    val spacingXs: Dp = 6.dp,
    val spacingS: Dp = 8.dp,
    val spacingSm: Dp = 10.dp,
    val spacingM: Dp = 12.dp,
    val spacingL: Dp = 16.dp,
    val spacingXl: Dp = 20.dp,
    val spacing2xl: Dp = 24.dp,
    val spacing3xl: Dp = 32.dp,
    val spacing4xl: Dp = 40.dp,
    val spacing5xl: Dp = 48.dp,
    val spacing6xl: Dp = 64.dp,
    val spacing7xl: Dp = 80.dp,
    val spacing8xl: Dp = 96.dp,

    // Radius (Bo góc)
    val radiusXs: Dp = 4.dp,
    val radiusS: Dp = 8.dp,
    val radiusSm: Dp = 10.dp,
    val radiusM: Dp = 12.dp,
    val radiusL: Dp = 16.dp,
    val radiusXl: Dp = 24.dp,
    val radius2xl: Dp = 32.dp,
    val radiusFull: Dp = 999.dp,

    // Elevation
    val elevationNone: Dp = 0.dp,
    val elevationS: Dp = 1.dp,
    val elevationM: Dp = 3.dp,
    val elevationL: Dp = 6.dp,
    val elevationXl: Dp = 8.dp,

    // Icon Sizes
    val icon3xs: Dp = 10.dp,
    val icon2xs: Dp = 12.dp,
    val iconXs: Dp = 14.dp,
    val iconS: Dp = 16.dp,
    val iconM: Dp = 20.dp,
    val iconL: Dp = 24.dp,
    val iconXl: Dp = 34.dp,
    val icon2xl: Dp = 40.dp,
    val icon3xl: Dp = 46.dp,

    val iconContainerL: Dp = 40.dp,
    val iconContainerM: Dp = 36.dp,
    val iconContainerS: Dp = 32.dp,
    val iconContainerXs: Dp = 30.dp,
    val iconContainer2xs: Dp = 24.dp,

    // Component Sizes
    val buttonHeightDefault: Dp = 48.dp,
    val buttonHeightXs: Dp = 30.dp,
    val buttonHeightS: Dp = 36.dp,
    val buttonHeightM: Dp = 44.dp,
    val buttonHeightL: Dp = 56.dp,
    val inputFieldHeight: Dp = 48.dp,
    val avatarSizeS: Dp = 38.dp,
    val avatarSizeM: Dp = 40.dp,
    val avatarSizeL: Dp = 44.dp,
    val avatarSizeXl: Dp = 56.dp,
    val fabM: Dp = 56.dp,
    val bottomNavHeight: Dp = 68.dp,
    val dividerHeight: Dp = 1.dp,
    
    // Border Width
    val borderWidthNone: Dp = 0.dp,
    val borderWidthS: Dp = 1.dp,
    val borderWidthM: Dp = 2.dp,
    val borderWidthL: Dp = 3.dp,

    // Specific App Sizes
    val loginLogoSize: Dp = 88.dp,
    val bannerHeightDefault: Dp = 160.dp,
    val cardHighlightWidth: Dp = 160.dp,
    val placeholderIllustrationSize: Dp = 120.dp,
    val handleWidth: Dp = 32.dp,
    val handleHeight: Dp = 4.dp,
    val bottomSheetImageHeight: Dp = 200.dp,

    // Responsive / Max Widths
    val contentMaxWidthDialog: Dp = 400.dp, // Giả định giá trị cho Phone
    val contentMaxWidthChat: Dp = 480.dp,
    val bottomSheetMaxWidth: Dp = 600.dp
)

val LocalStudentDimens = staticCompositionLocalOf { StudentDimens() }
