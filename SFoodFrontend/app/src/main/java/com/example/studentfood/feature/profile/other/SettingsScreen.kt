package com.example.studentfood.feature.profile.other

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.AppThemeManager
import com.example.studentfood.core.ui.theme.AppThemePreset
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.core.ui.theme.ThemeColorPickerSheet

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    notificationsEnabled: Boolean,
    onBackClick: () -> Unit,
    onPersonalInfoClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onFeedbackClick: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val activeThemePreset by AppThemeManager.currentPreset.collectAsState()
    var showThemePicker by remember { mutableStateOf(false) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.menu_settings),
                    onBackClick = onBackClick
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                SettingsSectionBlock(title = stringResource(R.string.section_account)) {
                    SettingsMenuRow(
                        iconRes = R.drawable.ic_user,
                        title = stringResource(R.string.title_personal_info),
                        onClick = onPersonalInfoClick
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                    SettingsMenuRow(
                        iconRes = R.drawable.ic_policy,
                        title = stringResource(R.string.menu_privacy_policy),
                        onClick = onPrivacyClick
                    )
                }

                SettingsSectionBlock(title = stringResource(R.string.section_preferences)) {
                    SettingsThemeColorRow(
                        preset = activeThemePreset,
                        onClick = { showThemePicker = true }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                    SettingsSwitchRow(
                        title = "Thông báo",
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsToggle
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                    SettingsSwitchRow(
                        title = "Chế độ tối",
                        checked = isDarkMode,
                        onCheckedChange = onDarkModeToggle
                    )
                }

                SettingsSectionBlock(title = stringResource(R.string.section_support)) {
                    SettingsMenuRow(
                        iconRes = R.drawable.ic_feedback,
                        title = stringResource(R.string.menu_feedback),
                        onClick = onFeedbackClick
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                    SettingsMenuRow(
                        iconRes = R.drawable.ic_info,
                        title = stringResource(R.string.menu_about),
                        onClick = onAboutClick
                    )
                }
            }
        }
    }

    if (showThemePicker) {
        ThemeColorPickerSheet(
            onDismissRequest = { showThemePicker = false }
        )
    }
}

@Composable
private fun SettingsThemeColorRow(
    preset: AppThemePreset,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = dimens.spacingM, vertical = dimens.spacingM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(preset.swatchStart, preset.swatchEnd)))
        )
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Chủ đề màu sắc",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(dimens.iconS)
        )
    }
}

@Composable
internal fun ProfileOtherTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SettingsSectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp)
        )
        Card(
            shape = RoundedCornerShape(dimens.radiusL),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
internal fun SettingsMenuRow(
    @DrawableRes iconRes: Int,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = dimens.spacingM, vertical = dimens.spacingM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = title,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(dimens.iconL)
        )
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(dimens.iconS)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true, name = "SettingsScreen - Light")
@Composable
private fun SettingsScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        SettingsScreen(
            isDarkMode = false,
            notificationsEnabled = true,
            onBackClick = {},
            onPersonalInfoClick = {},
            onPrivacyClick = {},
            onNotificationsToggle = {},
            onDarkModeToggle = {},
            onFeedbackClick = {},
            onAboutClick = {}
        )
    }
}

@Preview(showBackground = true, name = "SettingsScreen - Dark")
@Composable
private fun SettingsScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        SettingsScreen(
            isDarkMode = true,
            notificationsEnabled = true,
            onBackClick = {},
            onPersonalInfoClick = {},
            onPrivacyClick = {},
            onNotificationsToggle = {},
            onDarkModeToggle = {},
            onFeedbackClick = {},
            onAboutClick = {}
        )
    }
}
