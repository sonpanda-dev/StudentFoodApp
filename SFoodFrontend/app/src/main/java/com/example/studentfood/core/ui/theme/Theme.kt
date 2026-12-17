package com.example.studentfood.core.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

private const val THEME_ANIM_DURATION_MS = 320

@Composable
private fun Color.animateThemeColor(): Color {
    val animated by animateColorAsState(
        targetValue = this,
        animationSpec = tween(durationMillis = THEME_ANIM_DURATION_MS),
        label = "StudentThemeColor"
    )
    return animated
}

@Composable
private fun ColorScheme.animateColors(): ColorScheme = copy(
    primary = primary.animateThemeColor(),
    onPrimary = onPrimary.animateThemeColor(),
    primaryContainer = primaryContainer.animateThemeColor(),
    onPrimaryContainer = onPrimaryContainer.animateThemeColor(),
    secondary = secondary.animateThemeColor(),
    secondaryContainer = secondaryContainer.animateThemeColor(),
    tertiary = tertiary.animateThemeColor(),
    tertiaryContainer = tertiaryContainer.animateThemeColor(),
    onTertiaryContainer = onTertiaryContainer.animateThemeColor(),
    background = background.animateThemeColor(),
    surface = surface.animateThemeColor(),
    surfaceVariant = surfaceVariant.animateThemeColor()
)

@Composable
private fun StudentColors.animateBrandColors(): StudentColors = copy(
    bottomSheet = bottomSheet.animateThemeColor(),
    brandAccent = brandAccent.animateThemeColor(),
    brandAccentLight = brandAccentLight.animateThemeColor(),
    brandAccentDark = brandAccentDark.animateThemeColor(),
    brandText = brandText.animateThemeColor(),
    brandSoftContainer = brandSoftContainer.animateThemeColor(),
    brandCardBorder = brandCardBorder.animateThemeColor(),
    brandShadow = brandShadow.animateThemeColor()
)

@Composable
fun StudentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themePreset: AppThemePreset? = null,
    content: @Composable () -> Unit
) {
    val activePreset by AppThemeManager.currentPreset.collectAsState()
    val resolvedPreset = themePreset ?: activePreset

    val rawColorScheme = if (darkTheme) {
        resolvedPreset.toDarkColorScheme()
    } else {
        resolvedPreset.toLightColorScheme()
    }
    val rawStudentColors = if (darkTheme) {
        resolvedPreset.toDarkStudentColors()
    } else {
        resolvedPreset.toLightStudentColors()
    }

    val colorScheme = rawColorScheme.animateColors()
    val studentColors = rawStudentColors.animateBrandColors()
    val studentDimens = StudentDimens()

    CompositionLocalProvider(
        LocalStudentColors provides studentColors,
        LocalStudentDimens provides studentDimens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = rememberStudentTypography(),
            shapes = rememberStudentShapes(),
            content = content
        )
    }
}

object StudentTheme {
    val colors: StudentColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStudentColors.current

    val dimens: StudentDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalStudentDimens.current
}

// ==================== PREVIEWS ====================

@Composable
private fun ThemeColorPalettePreview() {
    val dimens = StudentTheme.dimens
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingL),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            listOf(
                Triple("Primary", colors.primary, colors.onPrimary),
                Triple("Secondary", colors.secondary, colors.onSecondary),
                Triple("Tertiary", colors.tertiary, colors.onTertiary),
                Triple("Error", colors.error, colors.onError),
                Triple("Surface", colors.surface, colors.onSurface),
                Triple("SurfaceVariant", colors.surfaceVariant, colors.onSurfaceVariant),
                Triple("BottomSheet", StudentTheme.colors.bottomSheet, colors.onSurface)
            ).forEach { (name, bg, fg) ->
                ThemeColorSwatch(name = name, containerColor = bg, contentColor = fg)
            }
        }
    }
}

@Composable
private fun ThemeColorSwatch(name: String, containerColor: Color, contentColor: Color) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(StudentTheme.dimens.spacingM)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

@Preview(showBackground = true, name = "StudentTheme Palette - Light")
@Composable
private fun StudentThemeLightPreview() {
    StudentTheme(darkTheme = false) {
        ThemeColorPalettePreview()
    }
}

@Preview(showBackground = true, name = "StudentTheme Palette - Dark")
@Composable
private fun StudentThemeDarkPreview() {
    StudentTheme(darkTheme = true) {
        ThemeColorPalettePreview()
    }
}
