package com.example.studentfood.feature.auth.common.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Animated pill toggle switching between Login ("Đăng nhập") and Register ("Đăng ký").
 */
@Composable
fun AuthModeToggle(
    isLoginMode: Boolean,
    enabled: Boolean,
    onModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(StudentTheme.dimens.spacing2xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthToggleSegment(
                text = "Đăng nhập",
                icon = Icons.AutoMirrored.Rounded.Login,
                selected = isLoginMode,
                enabled = enabled,
                onClick = { onModeChange(true) },
                modifier = Modifier.weight(1f)
            )
            AuthToggleSegment(
                text = "Đăng ký",
                icon = Icons.Rounded.PersonAdd,
                selected = !isLoginMode,
                enabled = enabled,
                onClick = { onModeChange(false) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AuthToggleSegment(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudentTheme.colors
    val dimens = StudentTheme.dimens
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "auth_toggle_fg"
    )

    val segmentModifier = if (selected) {
        modifier
            .height(dimens.buttonHeightM)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = colors.brandAccentDark.copy(alpha = 0.35f),
                spotColor = colors.brandAccentDark.copy(alpha = 0.35f)
            )
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(colors.brandAccentLight, colors.brandAccent)
                )
            )
    } else {
        modifier
            .height(dimens.buttonHeightM)
            .clip(CircleShape)
            .background(Color.Transparent)
    }

    Box(
        modifier = segmentModifier.clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(dimens.spacingXs))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = contentColor
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "AuthModeToggle - Light")
@Composable
private fun AuthModeToggleLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                AuthModeToggle(isLoginMode = true, enabled = true, onModeChange = {})
                AuthModeToggle(isLoginMode = false, enabled = true, onModeChange = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "AuthModeToggle - Dark")
@Composable
private fun AuthModeToggleDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                AuthModeToggle(isLoginMode = true, enabled = true, onModeChange = {})
                AuthModeToggle(isLoginMode = false, enabled = true, onModeChange = {})
            }
        }
    }
}
