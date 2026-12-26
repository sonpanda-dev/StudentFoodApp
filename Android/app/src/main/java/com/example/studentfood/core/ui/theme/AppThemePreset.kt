package com.example.studentfood.core.ui.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Các bộ màu chủ đề toàn app kiểu Messenger — hỗ trợ đầy đủ Light & Dark Mode.
 * Mỗi preset chỉ thay đổi nhóm màu thương hiệu (primary, tertiary, brandAccent...),
 * giữ nguyên các màu ngữ nghĩa (trạng thái mở/đóng, sao vàng, yêu thích, báo lỗi).
 */
enum class AppThemePreset(
    val id: String,
    val displayName: String,
    val description: String,
    // Preview gradient colors cho chấm tròn chọn chủ đề
    val swatchStart: Color,
    val swatchEnd: Color,
    // Light brand tokens
    val lightPrimary: Color,
    val lightPrimaryLight: Color,
    val lightPrimaryDark: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSoftContainer: Color,
    val lightCardBorder: Color,
    val lightSecondaryContainer: Color,
    // Dark brand tokens
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkBrandText: Color,
    val darkTertiary: Color,
    val darkTertiaryContainer: Color,
    // Background tint cực nhẹ cho chế độ tối
    val darkBackground: Color,
    val darkSurface: Color,
    val darkBottomSheet: Color,
    val darkSurfaceVariant: Color
) {
    PANDA_GREEN(
        id = "panda_green",
        displayName = "Xanh Panda",
        description = "Tươi mát • Mặc định",
        swatchStart = Color(0xFF43A018),
        swatchEnd = Color(0xFF72CF43),
        lightPrimary = Color(0xFF43A018),
        lightPrimaryLight = Color(0xFF56BA1F),
        lightPrimaryDark = Color(0xFF2F7D12),
        lightPrimaryContainer = Color(0xFFE4F4DA),
        lightOnPrimaryContainer = Color(0xFF1A430A),
        lightSoftContainer = Color(0xFFEAF6E2),
        lightCardBorder = Color(0xFFEAF3E6),
        lightSecondaryContainer = Color(0xFFF0F4EE),
        darkPrimary = Color(0xFF72CF43),
        darkOnPrimary = Color(0xFF0E2605),
        darkPrimaryContainer = Color(0xFF254B14),
        darkOnPrimaryContainer = Color(0xFFD9F7C6),
        darkBrandText = Color(0xFF8BE05C),
        darkTertiary = Color(0xFF9EE075),
        darkTertiaryContainer = Color(0xFF2C4A1E),
        darkBackground = Color(0xFF121412),
        darkSurface = Color(0xFF1D201D),
        darkBottomSheet = Color(0xFF171A17),
        darkSurfaceVariant = Color(0xFF2A2E2A)
    ),
    MESSENGER_BLUE(
        id = "messenger_blue",
        displayName = "Xanh Dương",
        description = "Hiện đại • Kiểu Messenger",
        swatchStart = Color(0xFF0078FF),
        swatchEnd = Color(0xFF00C6FF),
        lightPrimary = Color(0xFF0084FF),
        lightPrimaryLight = Color(0xFF38A1FF),
        lightPrimaryDark = Color(0xFF005EC4),
        lightPrimaryContainer = Color(0xFFE0F0FF),
        lightOnPrimaryContainer = Color(0xFF003266),
        lightSoftContainer = Color(0xFFEBF5FF),
        lightCardBorder = Color(0xFFDCEBFF),
        lightSecondaryContainer = Color(0xFFEEF3F8),
        darkPrimary = Color(0xFF5CB3FF),
        darkOnPrimary = Color(0xFF002447),
        darkPrimaryContainer = Color(0xFF0F3560),
        darkOnPrimaryContainer = Color(0xFFD4EAFF),
        darkBrandText = Color(0xFF7CC2FF),
        darkTertiary = Color(0xFF7ED0FF),
        darkTertiaryContainer = Color(0xFF153D66),
        darkBackground = Color(0xFF111317),
        darkSurface = Color(0xFF1B1F26),
        darkBottomSheet = Color(0xFF161A20),
        darkSurfaceVariant = Color(0xFF272D36)
    ),
    SUNSET_ORANGE(
        id = "sunset_orange",
        displayName = "Cam Ẩm Thực",
        description = "Ấm áp • Kích thích vị giác",
        swatchStart = Color(0xFFEA580C),
        swatchEnd = Color(0xFFFB923C),
        lightPrimary = Color(0xFFEA580C),
        lightPrimaryLight = Color(0xFFF97316),
        lightPrimaryDark = Color(0xFFC2410C),
        lightPrimaryContainer = Color(0xFFFFE8D6),
        lightOnPrimaryContainer = Color(0xFF521B03),
        lightSoftContainer = Color(0xFFFFF2E8),
        lightCardBorder = Color(0xFFFCE6D5),
        lightSecondaryContainer = Color(0xFFF7F2EE),
        darkPrimary = Color(0xFFFB923C),
        darkOnPrimary = Color(0xFF3B1302),
        darkPrimaryContainer = Color(0xFF5C260B),
        darkOnPrimaryContainer = Color(0xFFFFE4CC),
        darkBrandText = Color(0xFFFDBA74),
        darkTertiary = Color(0xFFFDBA74),
        darkTertiaryContainer = Color(0xFF5E2C12),
        darkBackground = Color(0xFF161311),
        darkSurface = Color(0xFF221D1A),
        darkBottomSheet = Color(0xFF1C1815),
        darkSurfaceVariant = Color(0xFF302925)
    ),
    BERRY_PINK(
        id = "berry_pink",
        displayName = "Hồng Trà Sữa",
        description = "Ngọt ngào • Trẻ trung",
        swatchStart = Color(0xFFE11D74),
        swatchEnd = Color(0xFFFF6BA8),
        lightPrimary = Color(0xFFE11D74),
        lightPrimaryLight = Color(0xFFEC4899),
        lightPrimaryDark = Color(0xFFAD1457),
        lightPrimaryContainer = Color(0xFFFDE2EE),
        lightOnPrimaryContainer = Color(0xFF56092B),
        lightSoftContainer = Color(0xFFFFEDF5),
        lightCardBorder = Color(0xFFF8DCE9),
        lightSecondaryContainer = Color(0xFFF6EFF3),
        darkPrimary = Color(0xFFF472B6),
        darkOnPrimary = Color(0xFF3D0620),
        darkPrimaryContainer = Color(0xFF5B183B),
        darkOnPrimaryContainer = Color(0xFFFFDCEB),
        darkBrandText = Color(0xFFF9A8D4),
        darkTertiary = Color(0xFFF9A8D4),
        darkTertiaryContainer = Color(0xFF611D42),
        darkBackground = Color(0xFF161215),
        darkSurface = Color(0xFF221C20),
        darkBottomSheet = Color(0xFF1C171A),
        darkSurfaceVariant = Color(0xFF30282D)
    ),
    ROYAL_PURPLE(
        id = "royal_purple",
        displayName = "Tím Vũ Trụ",
        description = "Cá tính • Nổi bật",
        swatchStart = Color(0xFF7C3AED),
        swatchEnd = Color(0xFFC084FC),
        lightPrimary = Color(0xFF7C3AED),
        lightPrimaryLight = Color(0xFF9333EA),
        lightPrimaryDark = Color(0xFF5B21B6),
        lightPrimaryContainer = Color(0xFFEDE5FF),
        lightOnPrimaryContainer = Color(0xFF2E1065),
        lightSoftContainer = Color(0xFFF4EFFF),
        lightCardBorder = Color(0xFFE7DDFC),
        lightSecondaryContainer = Color(0xFFF2F0F7),
        darkPrimary = Color(0xFFA78BFA),
        darkOnPrimary = Color(0xFF220A4D),
        darkPrimaryContainer = Color(0xFF351E6B),
        darkOnPrimaryContainer = Color(0xFFEBE4FF),
        darkBrandText = Color(0xFFC4B5FD),
        darkTertiary = Color(0xFFC4B5FD),
        darkTertiaryContainer = Color(0xFF3D2475),
        darkBackground = Color(0xFF131217),
        darkSurface = Color(0xFF1E1C25),
        darkBottomSheet = Color(0xFF18161F),
        darkSurfaceVariant = Color(0xFF2B2835)
    ),
    OCEAN_TEAL(
        id = "ocean_teal",
        displayName = "Ngọc Bích",
        description = "Dịu mắt • Thanh lịch",
        swatchStart = Color(0xFF0D9488),
        swatchEnd = Color(0xFF2DD4BF),
        lightPrimary = Color(0xFF0D9488),
        lightPrimaryLight = Color(0xFF14B8A6),
        lightPrimaryDark = Color(0xFF0F766E),
        lightPrimaryContainer = Color(0xFFDCF7F3),
        lightOnPrimaryContainer = Color(0xFF083D38),
        lightSoftContainer = Color(0xFFE8FAF7),
        lightCardBorder = Color(0xFFD7F2EE),
        lightSecondaryContainer = Color(0xFFEEF5F4),
        darkPrimary = Color(0xFF2DD4BF),
        darkOnPrimary = Color(0xFF042E2A),
        darkPrimaryContainer = Color(0xFF11423E),
        darkOnPrimaryContainer = Color(0xFFCCFBF1),
        darkBrandText = Color(0xFF5EEAD4),
        darkTertiary = Color(0xFF5EEAD4),
        darkTertiaryContainer = Color(0xFF154E49),
        darkBackground = Color(0xFF101515),
        darkSurface = Color(0xFF1A2121),
        darkBottomSheet = Color(0xFF151B1B),
        darkSurfaceVariant = Color(0xFF263030)
    ),
    CRIMSON_RED(
        id = "crimson_red",
        displayName = "Đỏ Cay Nồng",
        description = "Năng động • Rực rỡ",
        swatchStart = Color(0xFFDC2626),
        swatchEnd = Color(0xFFF87171),
        lightPrimary = Color(0xFFDC2626),
        lightPrimaryLight = Color(0xFFEF4444),
        lightPrimaryDark = Color(0xFF991B1B),
        lightPrimaryContainer = Color(0xFFFEE2E2),
        lightOnPrimaryContainer = Color(0xFF5C0B0B),
        lightSoftContainer = Color(0xFFFEF0F0),
        lightCardBorder = Color(0xFFFADADA),
        lightSecondaryContainer = Color(0xFFF7F0F0),
        darkPrimary = Color(0xFFF87171),
        darkOnPrimary = Color(0xFF450707),
        darkPrimaryContainer = Color(0xFF5C1919),
        darkOnPrimaryContainer = Color(0xFFFEE2E2),
        darkBrandText = Color(0xFFFCA5A5),
        darkTertiary = Color(0xFFFCA5A5),
        darkTertiaryContainer = Color(0xFF661E1E),
        darkBackground = Color(0xFF161212),
        darkSurface = Color(0xFF221C1C),
        darkBottomSheet = Color(0xFF1C1717),
        darkSurfaceVariant = Color(0xFF302727)
    ),
    MOCHA_COFFEE(
        id = "mocha_coffee",
        displayName = "Nâu Cà Phê",
        description = "Trầm ấm • Chill quán xá",
        swatchStart = Color(0xFF9A5B25),
        swatchEnd = Color(0xFFD4A373),
        lightPrimary = Color(0xFF9A5B25),
        lightPrimaryLight = Color(0xFFB87333),
        lightPrimaryDark = Color(0xFF6F3F14),
        lightPrimaryContainer = Color(0xFFF5E6D6),
        lightOnPrimaryContainer = Color(0xFF402208),
        lightSoftContainer = Color(0xFFFAF1E8),
        lightCardBorder = Color(0xFFEFE3D7),
        lightSecondaryContainer = Color(0xFFF5F1ED),
        darkPrimary = Color(0xFFD4A373),
        darkOnPrimary = Color(0xFF331A05),
        darkPrimaryContainer = Color(0xFF4A2E14),
        darkOnPrimaryContainer = Color(0xFFF7E7D7),
        darkBrandText = Color(0xFFE6BE98),
        darkTertiary = Color(0xFFE6BE98),
        darkTertiaryContainer = Color(0xFF543518),
        darkBackground = Color(0xFF151311),
        darkSurface = Color(0xFF211E1A),
        darkBottomSheet = Color(0xFF1B1815),
        darkSurfaceVariant = Color(0xFF2E2A24)
    );

    fun toLightColorScheme(): ColorScheme = lightColorScheme(
        primary = lightPrimary,
        onPrimary = StudentWhite,
        primaryContainer = lightPrimaryContainer,
        onPrimaryContainer = lightOnPrimaryContainer,
        secondary = md_theme_light_secondary,
        onSecondary = md_theme_light_onSecondary,
        secondaryContainer = lightSecondaryContainer,
        onSecondaryContainer = md_theme_light_onSecondaryContainer,
        tertiary = lightPrimaryDark,
        onTertiary = StudentWhite,
        tertiaryContainer = lightSoftContainer,
        onTertiaryContainer = lightOnPrimaryContainer,
        error = md_theme_light_error,
        onError = md_theme_light_onError,
        errorContainer = md_theme_light_errorContainer,
        onErrorContainer = md_theme_light_onErrorContainer,
        background = md_theme_light_background,
        onBackground = md_theme_light_onBackground,
        surface = md_theme_light_surface,
        onSurface = md_theme_light_onSurface,
        surfaceVariant = md_theme_light_surfaceVariant,
        onSurfaceVariant = md_theme_light_onSurfaceVariant,
        outline = md_theme_light_outline,
        outlineVariant = md_theme_light_outlineVariant
    )

    fun toDarkColorScheme(): ColorScheme = darkColorScheme(
        primary = darkPrimary,
        onPrimary = darkOnPrimary,
        primaryContainer = darkPrimaryContainer,
        onPrimaryContainer = darkOnPrimaryContainer,
        secondary = md_theme_dark_secondary,
        onSecondary = md_theme_dark_onSecondary,
        secondaryContainer = darkSurfaceVariant,
        onSecondaryContainer = md_theme_dark_onSecondaryContainer,
        tertiary = darkTertiary,
        onTertiary = darkOnPrimary,
        tertiaryContainer = darkTertiaryContainer,
        onTertiaryContainer = darkOnPrimaryContainer,
        error = md_theme_dark_error,
        onError = md_theme_dark_onError,
        errorContainer = md_theme_dark_errorContainer,
        onErrorContainer = md_theme_dark_onErrorContainer,
        background = darkBackground,
        onBackground = md_theme_dark_onBackground,
        surface = darkSurface,
        onSurface = md_theme_dark_onSurface,
        surfaceVariant = darkSurfaceVariant,
        onSurfaceVariant = md_theme_dark_onSurfaceVariant,
        outline = md_theme_dark_outline,
        outlineVariant = md_theme_dark_outlineVariant
    )

    fun toLightStudentColors(): StudentColors = StudentColors(
        isDark = false,
        bottomSheet = md_theme_light_bottom_sheet,
        shimmerBase = md_theme_light_shimmer_base,
        shimmerHighlight = md_theme_light_shimmer_highlight,
        statusOpen = status_open,
        statusOpenContainer = status_open_container,
        statusClosing = status_closing_soon,
        statusClosingContainer = status_closing_soon_container,
        statusClosed = status_closed,
        statusClosedContainer = status_closed_container,
        statusUnknown = status_unknown,
        success = SemanticSuccess,
        warning = SemanticWarning,
        error = SemanticError,
        brandAccent = lightPrimary,
        brandAccentLight = lightPrimaryLight,
        brandAccentDark = lightPrimaryDark,
        brandText = lightPrimaryDark,
        brandSoftContainer = lightSoftContainer,
        brandTitle = StudentBrandTitleLight,
        brandCardBorder = lightCardBorder,
        brandShadow = lightPrimary.copy(alpha = 0.16f),
        authDarkScrim = StudentAuthDarkScrim,
        starGold = SemanticStarGold,
        favoriteRed = SemanticFavoriteRed,
        medalGold = SemanticStarGold,
        medalSilver = SemanticMedalSilver,
        medalBronze = SemanticMedalBronze,
        mediaDarkBg = SemanticMediaDarkBg
    )

    fun toDarkStudentColors(): StudentColors = StudentColors(
        isDark = true,
        bottomSheet = darkBottomSheet,
        shimmerBase = md_theme_dark_shimmer_base,
        shimmerHighlight = md_theme_dark_shimmer_highlight,
        statusOpen = status_open_dark,
        statusOpenContainer = status_open_container_dark,
        statusClosing = status_closing_soon_dark,
        statusClosingContainer = status_closing_soon_container_dark,
        statusClosed = status_closed_dark,
        statusClosedContainer = status_closed_container_dark,
        statusUnknown = status_unknown_dark,
        success = SemanticSuccess,
        warning = SemanticWarning,
        error = SemanticError,
        brandAccent = darkPrimary,
        brandAccentLight = lightPrimaryLight,
        brandAccentDark = lightPrimaryDark,
        brandText = darkBrandText,
        brandSoftContainer = darkPrimaryContainer,
        brandTitle = StudentWhite,
        brandCardBorder = md_theme_dark_outlineVariant,
        brandShadow = darkPrimary.copy(alpha = 0.18f),
        authDarkScrim = StudentAuthDarkScrim,
        starGold = SemanticStarGold,
        favoriteRed = SemanticFavoriteRed,
        medalGold = SemanticStarGold,
        medalSilver = SemanticMedalSilver,
        medalBronze = SemanticMedalBronze,
        mediaDarkBg = SemanticMediaDarkBg
    )

    companion object {
        fun fromId(id: String?): AppThemePreset =
            entries.firstOrNull { it.id == id } ?: PANDA_GREEN
    }
}

/**
 * Bộ quản lý màu chủ đề toàn app reactive qua [StateFlow], lưu bền vững bằng SharedPreferences.
 * Khi gọi [setPreset], toàn bộ cây Compose bọc bởi [StudentTheme] tự động chuyển màu mượt mà
 * mà không cần recreate Activity.
 */
object AppThemeManager {

    private const val PREF_NAME = "SHARE_PREFERENCES_APP"
    private const val KEY_THEME_PRESET = "app_theme_preset_id"

    private val _currentPreset = MutableStateFlow(AppThemePreset.PANDA_GREEN)
    val currentPreset: StateFlow<AppThemePreset> = _currentPreset.asStateFlow()

    @JvmStatic
    fun init(context: Context) {
        val pref = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedId = pref.getString(KEY_THEME_PRESET, AppThemePreset.PANDA_GREEN.id)
        _currentPreset.value = AppThemePreset.fromId(savedId)
    }

    @JvmStatic
    fun setPreset(context: Context, preset: AppThemePreset) {
        _currentPreset.value = preset
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_PRESET, preset.id)
            .apply()
    }
}
