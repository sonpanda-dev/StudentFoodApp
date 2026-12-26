package com.example.studentfood.core.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class StudentColors(
    val isDark: Boolean,
    val bottomSheet: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val statusOpen: Color,
    val statusOpenContainer: Color,
    val statusClosing: Color,
    val statusClosingContainer: Color,
    val statusClosed: Color,
    val statusClosedContainer: Color,
    val statusUnknown: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    // Brand & Auth surface tokens (Green - Black - White)
    val brandAccent: Color,
    val brandAccentLight: Color,
    val brandAccentDark: Color,
    val brandText: Color,
    val brandSoftContainer: Color,
    val brandTitle: Color,
    val brandCardBorder: Color,
    val brandShadow: Color,
    val authDarkScrim: Color,
    // Semantic UI accents used across Home / Place / Community / Saved
    val starGold: Color,
    val favoriteRed: Color,
    val medalGold: Color,
    val medalSilver: Color,
    val medalBronze: Color,
    val mediaDarkBg: Color
)

val LocalStudentColors = staticCompositionLocalOf {
    StudentColors(
        isDark = false,
        bottomSheet = Color.Unspecified,
        shimmerBase = Color.Unspecified,
        shimmerHighlight = Color.Unspecified,
        statusOpen = Color.Unspecified,
        statusOpenContainer = Color.Unspecified,
        statusClosing = Color.Unspecified,
        statusClosingContainer = Color.Unspecified,
        statusClosed = Color.Unspecified,
        statusClosedContainer = Color.Unspecified,
        statusUnknown = Color.Unspecified,
        success = Color.Unspecified,
        warning = Color.Unspecified,
        error = Color.Unspecified,
        brandAccent = Color.Unspecified,
        brandAccentLight = Color.Unspecified,
        brandAccentDark = Color.Unspecified,
        brandText = Color.Unspecified,
        brandSoftContainer = Color.Unspecified,
        brandTitle = Color.Unspecified,
        brandCardBorder = Color.Unspecified,
        brandShadow = Color.Unspecified,
        authDarkScrim = Color.Unspecified,
        starGold = Color.Unspecified,
        favoriteRed = Color.Unspecified,
        medalGold = Color.Unspecified,
        medalSilver = Color.Unspecified,
        medalBronze = Color.Unspecified,
        mediaDarkBg = Color.Unspecified
    )
}

// ==================== BRAND PALETTE (GREEN, BLACK & WHITE) ====================
val StudentGreen = Color(0xFF43A018)
val StudentGreenLight = Color(0xFF56BA1F)
val StudentGreenDark = Color(0xFF2F7D12)
val StudentGreenSoft = Color(0xFFEAF6E2)
val StudentGreenTextDarkTheme = Color(0xFF8BE05C)
val StudentBrandTitleLight = Color(0xFF261C19)
val StudentCardBorderLight = Color(0xFFEAF3E6)
val StudentGreenShadow = Color(0x28388E16)
val StudentAuthDarkScrim = Color(0xB80E1610)
val StudentBlack = Color(0xFF121212)
val StudentWhite = Color(0xFFFFFFFF)
val StudentGrayLight = Color(0xFFF5F5F5)
val StudentGrayDark = Color(0xFF424242)

// ==================== MATERIAL 3 - LIGHT ====================
val md_theme_light_primary = Color(0xFF43A018)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFE4F4DA)
val md_theme_light_onPrimaryContainer = Color(0xFF1A430A)

val md_theme_light_secondary = Color(0xFF222422)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFFF0F4EE)
val md_theme_light_onSecondaryContainer = Color(0xFF181A18)

val md_theme_light_tertiary = Color(0xFF2F7D12)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFDDF5CC)
val md_theme_light_onTertiaryContainer = Color(0xFF16380B)

val md_theme_light_error = Color(0xFFBA1A1A)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFFFDAD6)
val md_theme_light_onErrorContainer = Color(0xFF410002)

val md_theme_light_background = Color(0xFFFFFFFF)
val md_theme_light_onBackground = Color(0xFF161816)

val md_theme_light_surface = Color(0xFFFFFFFF)
val md_theme_light_bottom_sheet = Color(0xFFFAFAFA)
val md_theme_light_onSurface = Color(0xFF161816)

val md_theme_light_surfaceVariant = Color(0xFFF2F4F1)
val md_theme_light_onSurfaceVariant = Color(0xFF4A4E4A)

val md_theme_light_outline = Color(0xFFBFC6BC)
val md_theme_light_outlineVariant = Color(0xFFE2E7E0)

val md_theme_light_shimmer_highlight = Color(0xFFE0E0E0)
val md_theme_light_shimmer_base = Color(0xFFF5F5F5)

// ==================== MATERIAL 3 - DARK ====================
val md_theme_dark_primary = Color(0xFF72CF43)
val md_theme_dark_onPrimary = Color(0xFF0E2605)
val md_theme_dark_primaryContainer = Color(0xFF254B14)
val md_theme_dark_onPrimaryContainer = Color(0xFFD9F7C6)

val md_theme_dark_secondary = Color(0xFFD0D5CE)
val md_theme_dark_onSecondary = Color(0xFF141714)
val md_theme_dark_secondaryContainer = Color(0xFF252925)
val md_theme_dark_onSecondaryContainer = Color(0xFFE6EBE4)

val md_theme_dark_tertiary = Color(0xFF9EE075)
val md_theme_dark_onTertiary = Color(0xFF15320A)
val md_theme_dark_tertiaryContainer = Color(0xFF2C4A1E)
val md_theme_dark_onTertiaryContainer = Color(0xFFDDF5CC)

val md_theme_dark_error = Color(0xFFFFB4AB)
val md_theme_dark_onError = Color(0xFF690005)
val md_theme_dark_errorContainer = Color(0xFF93000A)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)

val md_theme_dark_background = Color(0xFF121412)
val md_theme_dark_onBackground = Color(0xFFFFFFFF)

val md_theme_dark_surface = Color(0xFF1D201D)
val md_theme_dark_bottom_sheet = Color(0xFF171A17)
val md_theme_dark_onSurface = Color(0xFFFFFFFF)

val md_theme_dark_surfaceVariant = Color(0xFF2A2E2A)
val md_theme_dark_onSurfaceVariant = Color(0xFFBDC4BB)

val md_theme_dark_outline = Color(0xFF6F776E)
val md_theme_dark_outlineVariant = Color(0xFF393F39)

val md_theme_dark_shimmer_base = Color(0xFF212121)
val md_theme_dark_shimmer_highlight = Color(0xFF303030)

// ==================== RESTAURANT OPEN STATUS - LIGHT ====================
val status_open = Color(0xFF4CAF50)
val status_open_container = Color(0xFFE8F5E9)
val status_open_card = Color(0xFFF1F8E9)

val status_closing_soon = Color(0xFFFF9800)
val status_closing_soon_container = Color(0xFFFFF3E0)
val status_closing_soon_card = Color(0xFFFFF8E1)

val status_closing_in_minutes = Color(0xFFFF5722)
val status_closing_in_minutes_container = Color(0xFFFBE9E7)
val status_closing_in_minutes_card = Color(0xFFFFCCBC)

val status_closed = Color(0xFFF44336)
val status_closed_container = Color(0xFFFFEBEE)
val status_closed_card = Color(0xFFFFCDD2)

val status_unknown = Color(0xFF9E9E9E)
val status_unknown_container = Color(0xFFF5F5F5)
val status_unknown_card = Color(0xFFFAFAFA)

val status_unavailable = Color(0xFF607D8B)
val status_unavailable_container = Color(0xFFECEFF1)
val status_unavailable_card = Color(0xFFCFD8DC)

// ==================== RESTAURANT OPEN STATUS - DARK ====================
val status_open_dark = Color(0xFF81C784)
val status_open_container_dark = Color(0xFF1B5E20)
val status_open_card_dark = Color(0xFF2E7D32)

val status_closing_soon_dark = Color(0xFFFFB74D)
val status_closing_soon_container_dark = Color(0xFFE65100)
val status_closing_soon_card_dark = Color(0xFFEF6C00)

val status_closing_in_minutes_dark = Color(0xFFFF8A65)
val status_closing_in_minutes_container_dark = Color(0xFFBF360C)
val status_closing_in_minutes_card_dark = Color(0xFFD84315)

val status_closed_dark = Color(0xFFE57373)
val status_closed_container_dark = Color(0xFFB71C1C)
val status_closed_card_dark = Color(0xFFC62828)

val status_unknown_dark = Color(0xFFBDBDBD)
val status_unknown_container_dark = Color(0xFF424242)
val status_unknown_card_dark = Color(0xFF616161)

val status_unavailable_dark = Color(0xFF90A4AE)
val status_unavailable_container_dark = Color(0xFF263238)
val status_unavailable_card_dark = Color(0xFF37474F)

// ==================== SEMANTIC HELPERS ====================
val SemanticSuccess = Color(0xFF4CAF50)
val SemanticWarning = Color(0xFFFF9800)
val SemanticError = Color(0xFFF44336)
val SemanticStarGold = Color(0xFFFFB300)
val SemanticFavoriteRed = Color(0xFFE53935)
val SemanticMedalSilver = Color(0xFF90A4AE)
val SemanticMedalBronze = Color(0xFFCD7F32)
val SemanticMediaDarkBg = Color(0xFF1E1E1E)
