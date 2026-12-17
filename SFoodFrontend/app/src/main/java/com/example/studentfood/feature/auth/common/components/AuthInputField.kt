package com.example.studentfood.feature.auth.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Shared styled text input field for Auth screens, synced with [StudentTheme].
 * Supports either [leadingIconVector] or [leadingIconRes].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String?,
    enabled: Boolean,
    @DrawableRes leadingIconRes: Int? = null,
    modifier: Modifier = Modifier,
    leadingIconVector: ImageVector? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(dimens.radiusL)

    val unfocusedContainer = MaterialTheme.colorScheme.surfaceVariant
    val focusedContainer = if (studentColors.isDark) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        studentColors.brandSoftContainer.copy(alpha = 0.45f)
    }
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    val placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)

    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = focusedContainer,
        unfocusedContainerColor = unfocusedContainer,
        disabledContainerColor = unfocusedContainer.copy(alpha = 0.6f),
        errorContainerColor = unfocusedContainer,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = iconColor,
        disabledLeadingIconColor = iconColor.copy(alpha = 0.5f),
        errorLeadingIconColor = MaterialTheme.colorScheme.error
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            enabled = enabled,
            singleLine = true,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
        ) { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = true,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                isError = errorText != null,
                placeholder = {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = placeholderColor
                    )
                },
                leadingIcon = if (leadingIconVector != null || leadingIconRes != null) {
                    {
                        if (leadingIconVector != null) {
                            Icon(
                                imageVector = leadingIconVector,
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconM)
                            )
                        } else if (leadingIconRes != null) {
                            Icon(
                                painter = painterResource(leadingIconRes),
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconM)
                            )
                        }
                    }
                } else {
                    null
                },
                trailingIcon = trailingIcon,
                colors = colors,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = enabled,
                        isError = errorText != null,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = shape,
                        focusedBorderThickness = 1.5.dp,
                        unfocusedBorderThickness = 0.dp
                    )
                }
            )
        }

        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 14.dp, top = dimens.spacing2xs)
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "AuthInputField - Light")
@Composable
private fun AuthInputFieldLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                AuthInputField(
                    value = "student@fpt.edu.vn",
                    onValueChange = {},
                    placeholder = "Email",
                    errorText = null,
                    enabled = true,
                    leadingIconVector = Icons.Rounded.Email
                )
                AuthInputField(
                    value = "123",
                    onValueChange = {},
                    placeholder = "Mật khẩu",
                    errorText = "Mật khẩu phải chứa ít nhất 6 ký tự",
                    enabled = true,
                    leadingIconVector = Icons.Rounded.Key
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "AuthInputField - Dark")
@Composable
private fun AuthInputFieldDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingM)
            ) {
                AuthInputField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Email",
                    errorText = null,
                    enabled = true,
                    leadingIconVector = Icons.Rounded.Email
                )
                AuthInputField(
                    value = "invalid",
                    onValueChange = {},
                    placeholder = "Email",
                    errorText = "Email không đúng định dạng",
                    enabled = true,
                    leadingIconVector = Icons.Rounded.Email
                )
            }
        }
    }
}
