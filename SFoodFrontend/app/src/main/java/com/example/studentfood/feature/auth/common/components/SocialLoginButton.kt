package com.example.studentfood.feature.auth.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Outlined pill button for third-party social sign-in (Google, Facebook).
 */
@Composable
fun SocialLoginButton(
    text: String,
    @DrawableRes iconRes: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(46.dp),
        shape = CircleShape,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = dimens.spacingM)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = text,
            tint = Color.Unspecified,
            modifier = Modifier.size(dimens.iconM)
        )
        Spacer(modifier = Modifier.width(dimens.spacingS))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "SocialLoginButton - Light")
@Composable
private fun SocialLoginButtonLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(StudentTheme.dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                SocialLoginButton(
                    text = "Google",
                    iconRes = R.drawable.ic_google,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                SocialLoginButton(
                    text = "Facebook",
                    iconRes = R.drawable.ic_facebook,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "SocialLoginButton - Dark")
@Composable
private fun SocialLoginButtonDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(StudentTheme.dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                SocialLoginButton(
                    text = "Google",
                    iconRes = R.drawable.ic_google,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                SocialLoginButton(
                    text = "Facebook",
                    iconRes = R.drawable.ic_facebook,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
