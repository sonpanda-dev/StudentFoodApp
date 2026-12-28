package com.example.studentfood.core.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.studentfood.R

// ==================== 1. BUTTONS ====================

/** Tương đương @style/ButtonMaxWidthStyle */
@Composable
fun StudentPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val dimens = StudentTheme.dimens
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.buttonHeightDefault),
        shape = RoundedCornerShape(dimens.radiusL),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = dimens.spacingL),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = dimens.elevationS
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimens.iconS),
                strokeWidth = dimens.borderWidthM,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Nút CTA pill gradient xanh lá chủ đạo (dùng chung cho luồng Auth & các CTA nổi bật) */
@Composable
fun StudentGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 52.dp,
    showTrailingChevron: Boolean = true
) {
    val colors = StudentTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled && !isLoading) 1f else 0.65f)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = colors.brandAccent.copy(alpha = 0.45f),
                spotColor = colors.brandAccent.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        colors.brandAccentLight,
                        colors.brandAccent,
                        colors.brandAccentDark
                    )
                )
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            if (showTrailingChevron) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 18.dp)
                        .size(22.dp)
                )
            }
        }
    }
}

/** Nút phụ dạng pill viền xanh chủ đạo */
@Composable
fun StudentOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    leadingIcon: ImageVector? = null
) {
    val colors = StudentTheme.colors
    val containerColor = if (colors.isDark) MaterialTheme.colorScheme.surface else StudentWhite
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = CircleShape,
        border = BorderStroke(1.2.dp, colors.brandAccent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = colors.brandText
        )
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = colors.brandAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.brandText
        )
    }
}

/** Tương đương @style/ButtonFilledSmallStyle / @style/StudentButton.Primary */
@Composable
fun StudentSmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val dimens = StudentTheme.dimens
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = dimens.buttonHeightS),
        shape = RoundedCornerShape(dimens.radiusM),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = dimens.spacingM)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium)
    }
}

/** Tương đương @style/ButtonOutlinedSmallStyle */
@Composable
fun StudentOutlinedSmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val dimens = StudentTheme.dimens
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = dimens.buttonHeightS),
        shape = RoundedCornerShape(dimens.radiusM),
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary
        ),
        contentPadding = PaddingValues(horizontal = dimens.spacingM)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium)
    }
}

// ==================== 2. TEXT INPUT & SEARCH ====================

/** Tương đương @style/TextInputLayoutStyle (gọn nhẹ chiều cao ~44dp) */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val dimens = StudentTheme.dimens
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(dimens.radiusM)
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = resolvedInteraction,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
        ) { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = VisualTransformation.None,
                interactionSource = resolvedInteraction,
                isError = errorText != null,
                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                placeholder = placeholder?.let { hint ->
                    {
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                },
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                colors = colors,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = enabled,
                        isError = errorText != null,
                        interactionSource = resolvedInteraction,
                        colors = colors,
                        shape = shape
                    )
                }
            )
        }
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp, top = 3.dp)
            )
        }
    }
}

/** Tương đương @style/SearchStyle (gọn nhẹ chiều cao 42dp) */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Tìm kiếm...",
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = query,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            colors = colors,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interactionSource,
                    colors = colors,
                    shape = CircleShape
                )
            }
        )
    }
}

// ==================== 3. CARDS ====================

/** Tương đương @style/ItemCard & @style/SelectedItemCard */
@Composable
fun StudentSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) {
            BorderStroke(
                width = dimens.borderWidthM,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            BorderStroke(
                width = dimens.borderWidthS,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

/** Card nổi bo góc 28dp với đổ bóng xanh dịu (dùng chung cho Auth dialog cards) */
@Composable
fun StudentFloatingCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    content: @Composable () -> Unit
) {
    val colors = StudentTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val cardColor = if (colors.isDark) MaterialTheme.colorScheme.surface else StudentWhite
    Surface(
        modifier = modifier,
        shape = shape,
        color = cardColor,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, colors.brandCardBorder),
        content = content
    )
}

/** Tương đương @style/WaterCard */
@Composable
fun StudentWaterCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(dimens.radiusXl),
        colors = CardDefaults.cardColors(containerColor = Color(0xE6FFFFFF)),
        border = BorderStroke(dimens.borderWidthM, Color(0xA0FFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

// ==================== 4. CHIPS & BADGES ====================

/** Tương đương @style/ChipStatusStyle & @style/ChipBadgeStyle */
@Composable
fun StudentStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = dimens.spacingS,
                vertical = dimens.spacing3xs
            )
        )
    }
}

// ==================== 5. BOTTOM SHEET ====================

/** Tương đương @style/StudentBottomSheetStyle */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    properties: ModalBottomSheetProperties = ModalBottomSheetProperties(),
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = StudentBottomSheetShape(),
        containerColor = StudentTheme.colors.bottomSheet,
        tonalElevation = dimens.elevationXl,
        properties = properties
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimens.spacingXl,
                    end = dimens.spacingXl,
                    top = dimens.spacingM,
                    bottom = dimens.spacing2xl
                ),
            content = content
        )
    }
}

// ==================== 6. BRAND & BACKGROUNDS ====================

/**
 * DynaPuff Variable Font (wght: 400..700, wdth: 75..100).
 * Khai báo rõ variationSettings cho từng weight để Android (API 26+) nội suy đúng trục `wght`
 * như trình duyệt Web (tránh load mặc định 400 rồi vẽ faux-bold).
 */
@OptIn(ExperimentalTextApi::class)
private val BrandLogoFontFamily = FontFamily(
    Font(
        resId = R.font.font_logo,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.font_logo,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.font_logo,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.font_logo,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.font_logo,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.width(100f)
        )
    )
)

/**
 * Logo chữ "SFood" đồng bộ với bản Web (BrandLogo.tsx):
 * chữ "S" màu brandAccent, chữ "Food" màu brandTitle, DynaPuff Bold (wght=700), tracking -0.03em.
 */
@Composable
fun StudentBrandLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 46.sp
) {
    val colors = StudentTheme.colors
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = colors.brandAccent)) {
                append("S")
            }
            withStyle(SpanStyle(color = colors.brandTitle)) {
                append("Food")
            }
        },
        fontFamily = BrandLogoFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = fontSize,
        letterSpacing = (-0.03f).em,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
    )
}

/** Nét cong xanh điểm nhấn dưới tagline thương hiệu */
@Composable
fun StudentBrandSwoosh(
    modifier: Modifier = Modifier,
    width: Dp = 126.dp,
    height: Dp = 8.dp,
    strokeWidth: Dp = 3.dp
) {
    val colors = StudentTheme.colors
    Canvas(
        modifier = modifier
            .width(width)
            .height(height)
    ) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.85f)
            quadraticTo(
                size.width * 0.48f,
                0f,
                size.width,
                size.height * 0.45f
            )
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.brandAccentLight,
                    colors.brandAccent,
                    colors.brandAccent.copy(alpha = 0.2f)
                )
            ),
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

/** Nền gradient + vầng sáng ambient đồng bộ Splash cho toàn bộ luồng Auth (Splash, Onboarding, Login, SavedLogin, VerifyEmail, PersonalInfo, SelectUniversity) */
@Composable
fun StudentAuthBackground(
    modifier: Modifier = Modifier,
    blockUnderlyingTouches: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val studentColors = StudentTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val isDark = studentColors.isDark

    val bgColors = remember(isDark, colorScheme.background, colorScheme.surface, studentColors.brandSoftContainer) {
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
                studentColors.brandSoftContainer.copy(alpha = 0.70f)
            )
        }
    }

    val accent = studentColors.brandAccent
    val accentLight = studentColors.brandAccentLight
    val warmGlow = if (isDark) studentColors.brandAccentDark else studentColors.brandSoftContainer

    val rootModifier = if (blockUnderlyingTouches) {
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    } else {
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
    }

    Box(modifier = rootModifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Vầng sáng xanh lục góc trên trái (đồng bộ Splash)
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

            // Hào quang dịu ở vùng giữa màn hình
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

            // Điểm nhấn góc dưới phải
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
        content()
    }
}

/** Thẻ yêu cầu đăng nhập dùng chung cho Profile, Community và các màn hình chế độ khách */
@Composable
fun StudentGuestLoginCard(
    title: String,
    description: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBrandLogo: Boolean = true,
    icon: ImageVector? = null
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = dimens.spacingXl),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showBrandLogo) {
                    StudentBrandLogo(fontSize = 30.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Surface(
                    shape = CircleShape,
                    color = studentColors.brandSoftContainer,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_user_bg),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                StudentGradientButton(
                    text = actionText,
                    onClick = onActionClick,
                    height = 48.dp
                )
            }
        }
    }
}

/**
 * Nền chuẩn toàn app: nền [MaterialTheme.colorScheme.surface] kết hợp lớp ánh sáng xanh dịu
 * (`tertiaryContainer` alpha 0.42) chuyển mượt sang trong suốt ở phần trên.
 */
@Composable
fun StudentAmbientBackground(
    modifier: Modifier = Modifier,
    glowHeight: Dp = 280.dp,
    glowAlpha: Float = 0.42f,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = containerColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(glowHeight)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
            content()
        }
    }
}

// ==================== 7. SWITCH ====================

/** Switch compact chiều cao thấp (~22dp) thay thế Switch Material3 mặc định (~32dp) */
@Composable
fun StudentSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val trackWidth = 40.dp
    val trackHeight = 22.dp
    val thumbSize = 18.dp
    val inset = 2.dp
    val travel = trackWidth - thumbSize - inset * 2

    val fraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(150),
        label = "studentSwitch"
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant
            checked -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(150),
        label = "studentSwitchTrack"
    )

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .clip(RoundedCornerShape(trackHeight / 2))
            .background(trackColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .padding(inset)
                .offset(x = travel * fraction)
                .size(thumbSize)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

// ==================== PREVIEWS ====================

@Composable
private fun ComponentsShowcase() {
    val dimens = StudentTheme.dimens
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingL),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            StudentBrandLogo(fontSize = 36.sp)
            StudentBrandSwoosh()
            StudentGradientButton(text = "Gradient CTA", onClick = {})
            StudentOutlinedPillButton(text = "Outlined Pill", onClick = {})
            StudentPrimaryButton(text = "Primary Button", onClick = {})
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                StudentSmallButton(text = "Small Button", onClick = {})
                StudentOutlinedSmallButton(text = "Outlined Small", onClick = {})
            }
            StudentTextField(
                value = "student@fpt.edu.vn",
                onValueChange = {},
                label = "Email"
            )
            StudentSearchField(
                query = "Bún đậu",
                onQueryChange = {},
                placeholder = "Tìm kiếm quán ăn..."
            )
            StudentSelectableCard(selected = true, onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Selected Item Card",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(dimens.spacingM)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                StudentStatusBadge(
                    text = "Đang mở cửa",
                    containerColor = StudentTheme.colors.statusOpenContainer,
                    contentColor = StudentTheme.colors.statusOpen
                )
                StudentStatusBadge(
                    text = "Sắp đóng cửa",
                    containerColor = StudentTheme.colors.statusClosingContainer,
                    contentColor = StudentTheme.colors.statusClosing
                )
                StudentStatusBadge(
                    text = "Đã đóng cửa",
                    containerColor = StudentTheme.colors.statusClosedContainer,
                    contentColor = StudentTheme.colors.statusClosed
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Components - Light")
@Composable
private fun ComponentsLightPreview() {
    StudentTheme(darkTheme = false) {
        ComponentsShowcase()
    }
}

@Preview(showBackground = true, name = "Components - Dark")
@Composable
private fun ComponentsDarkPreview() {
    StudentTheme(darkTheme = true) {
        ComponentsShowcase()
    }
}
