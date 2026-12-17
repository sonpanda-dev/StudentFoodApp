package com.example.studentfood.feature.auth.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAuthBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentBrandSwoosh
import com.example.studentfood.core.ui.theme.StudentFloatingCard
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.auth.common.components.AuthInputField
import com.example.studentfood.feature.auth.common.components.AuthModeToggle
import com.example.studentfood.feature.auth.common.components.SocialLoginButton

/**
 * Stateless UI của màn hình Đăng nhập & Đăng ký, dùng hoàn toàn [StudentTheme].
 */
@Composable
fun LoginContent(
    uiState: LoginUiState,
    onModeChange: (Boolean) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val focusManager = LocalFocusManager.current
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val cardColor = MaterialTheme.colorScheme.surface
    val iconTint = MaterialTheme.colorScheme.onSurfaceVariant

    StudentAuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = dimens.spacing2xl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StudentFloatingCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidthChat)
                    .padding(horizontal = dimens.spacingXl)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingXl)
                        .padding(top = 28.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Brand logo nằm trong card trắng
                    StudentBrandLogo(fontSize = 42.sp)

                    //Spacer(modifier = Modifier.height(dimens.spacing2xs))

                    StudentBrandSwoosh(width = 110.dp)

                    Spacer(modifier = Modifier.height(22.dp))

                    AuthModeToggle(
                        isLoginMode = uiState.isLoginMode,
                        enabled = !uiState.isLoading,
                        onModeChange = onModeChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingXs)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Email
                    AuthInputField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        placeholder = stringResource(R.string.email_hint),
                        errorText = uiState.emailError,
                        enabled = !uiState.isLoading,
                        leadingIconVector = Icons.Rounded.Email,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        trailingIcon = if (uiState.email.isNotEmpty()) {
                            {
                                IconButton(onClick = { onEmailChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Xóa email",
                                        tint = iconTint,
                                        modifier = Modifier.size(dimens.iconM)
                                    )
                                }
                            }
                        } else {
                            null
                        }
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingM))

                    // Password
                    AuthInputField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        placeholder = "Mật khẩu",
                        errorText = uiState.passwordError,
                        enabled = !uiState.isLoading,
                        leadingIconVector = Icons.Rounded.Key,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (uiState.isLoginMode) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = {
                                focusManager.clearFocus()
                                onSubmit()
                            }
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                    tint = iconTint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    )

                    // Forgot Password link (Login mode)
                    AnimatedVisibility(
                        visible = uiState.isLoginMode,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimens.spacingS),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(dimens.radiusS))
                                    .clickable(
                                        enabled = !uiState.isLoading,
                                        onClick = onForgotPassword
                                    )
                                    .padding(
                                        horizontal = dimens.spacing2xs,
                                        vertical = dimens.spacing2xs
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quên mật khẩu?",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = studentColors.brandText
                                )
                            }
                        }
                    }

                    // Confirm Password (Register mode)
                    AnimatedVisibility(
                        visible = !uiState.isLoginMode,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(dimens.spacingM))
                            AuthInputField(
                                value = uiState.confirmPassword,
                                onValueChange = onConfirmPasswordChange,
                                placeholder = "Xác nhận mật khẩu",
                                errorText = uiState.confirmPasswordError,
                                enabled = !uiState.isLoading,
                                leadingIconVector = Icons.Rounded.Key,
                                visualTransformation = if (confirmPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        onSubmit()
                                    }
                                ),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            confirmPasswordVisible = !confirmPasswordVisible
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = if (confirmPasswordVisible) {
                                                "Ẩn mật khẩu xác nhận"
                                            } else {
                                                "Hiện mật khẩu xác nhận"
                                            },
                                            tint = iconTint,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Green CTA Button (không hiện mũi tên >)
                    StudentGradientButton(
                        text = if (uiState.isLoginMode) "Đăng nhập" else "Đăng ký",
                        enabled = !uiState.isLoading,
                        showTrailingChevron = false,
                        onClick = {
                            focusManager.clearFocus()
                            onSubmit()
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Divider "Hoặc"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = dimens.dividerHeight,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Text(
                            text = stringResource(R.string.or_text),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = dimens.dividerHeight,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingL))

                    // Social Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        SocialLoginButton(
                            text = stringResource(R.string.google_text),
                            iconRes = R.drawable.ic_google,
                            enabled = !uiState.isLoading,
                            onClick = onGoogleClick,
                            modifier = Modifier.weight(1f)
                        )
                        SocialLoginButton(
                            text = stringResource(R.string.facebook_text),
                            iconRes = R.drawable.ic_facebook,
                            enabled = !uiState.isLoading,
                            onClick = onFacebookClick,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Guest text action (in đậm, không viền)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(dimens.radiusS))
                            .clickable(enabled = !uiState.isLoading, onClick = onGuestClick)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = studentColors.brandText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Vào với tư cách khách",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = studentColors.brandText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(dimens.radiusL),
                    color = cardColor,
                    tonalElevation = dimens.elevationXl
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(dimens.spacing2xl)
                            .size(dimens.icon2xl),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Login - Light")
@Composable
private fun LoginContentLightPreview() {
    StudentTheme(darkTheme = false) {
        LoginContent(
            uiState = LoginUiState(
                isLoginMode = true,
                email = "",
                password = ""
            ),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onForgotPassword = {},
            onGoogleClick = {},
            onFacebookClick = {},
            onGuestClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Register - Light")
@Composable
private fun LoginContentRegisterLightPreview() {
    StudentTheme(darkTheme = false) {
        LoginContent(
            uiState = LoginUiState(
                isLoginMode = false,
                email = "student@fpt.edu.vn",
                password = "password123",
                confirmPassword = "password123"
            ),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onForgotPassword = {},
            onGoogleClick = {},
            onFacebookClick = {},
            onGuestClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Login - Validation Error")
@Composable
private fun LoginContentErrorPreview() {
    StudentTheme(darkTheme = false) {
        LoginContent(
            uiState = LoginUiState(
                isLoginMode = true,
                email = "invalid-email",
                password = "123",
                emailError = "Email không đúng định dạng",
                passwordError = "Mật khẩu phải chứa ít nhất 6 ký tự"
            ),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onForgotPassword = {},
            onGoogleClick = {},
            onFacebookClick = {},
            onGuestClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Register - Dark")
@Composable
private fun LoginContentRegisterDarkPreview() {
    StudentTheme(darkTheme = true) {
        LoginContent(
            uiState = LoginUiState(
                isLoginMode = false,
                email = "newstudent@fpt.edu.vn"
            ),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onForgotPassword = {},
            onGoogleClick = {},
            onFacebookClick = {},
            onGuestClick = {}
        )
    }
}