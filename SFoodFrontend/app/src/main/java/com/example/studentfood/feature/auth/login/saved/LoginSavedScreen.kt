package com.example.studentfood.feature.auth.login.saved

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAuthBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentBrandSwoosh
import com.example.studentfood.core.ui.theme.StudentFloatingCard
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentOutlinedPillButton
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.auth.SavedAccountData
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.auth.common.components.AuthInputField
import com.example.studentfood.feature.auth.common.findFragmentActivity
import com.example.studentfood.feature.auth.common.maskEmail
import com.example.studentfood.feature.auth.common.resolveAvatarModel
import com.example.studentfood.feature.auth.login.rememberGoogleSignInHandle

/**
 * Stateful Route kết nối [LoginSavedAccountViewModel], Google Sign-In, BiometricPrompt và điều hướng.
 */
@Composable
fun LoginSavedRoute(
    viewModel: LoginSavedAccountViewModel,
    onSwitchToNormalLogin: () -> Unit,
    onLoginSuccess: (User.Role?) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val uiState by viewModel.uiState.collectAsState()

    var showBiometricDisabledDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    val googleSignInHandle = rememberGoogleSignInHandle(
        onIdTokenReceived = viewModel::loginWithGoogle,
        onError = { message ->
            viewModel.setLoading(false)
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    )

    LaunchedEffect(Unit) {
        viewModel.loadSavedAccount()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is LoginSavedEvent.LoginSuccess -> onLoginSuccess(event.role)
                LoginSavedEvent.NoSavedAccount -> onSwitchToNormalLogin()
                is LoginSavedEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun performGoogleLogin() {
        if (uiState.isLoading) return
        viewModel.setLoading(true)
        googleSignInHandle.trySilentSignIn(
            expectedEmail = uiState.savedAccount?.email,
            onTokenReady = { idToken -> viewModel.loginWithGoogle(idToken) },
            onFallback = {
                viewModel.setLoading(false)
                googleSignInHandle.launchInteractiveSignIn()
            }
        )
    }

    fun checkAndLaunchBiometric() {
        val saved = uiState.savedAccount
        if (saved == null || !saved.isBiometricEnabled) {
            showBiometricDisabledDialog = true
            return
        }

        val hostActivity = activity ?: run {
            Toast.makeText(
                context,
                "Tính năng sinh trắc học tạm thời không khả dụng",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val biometricManager = BiometricManager.from(context)
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
        )

        when (canAuthenticate) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(
                    hostActivity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                                errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                                errorCode != BiometricPrompt.ERROR_CANCELED
                            ) {
                                Toast.makeText(
                                    context,
                                    "Lỗi sinh trắc học: $errString",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            super.onAuthenticationSucceeded(result)
                            val currentSaved = viewModel.uiState.value.savedAccount
                            if (currentSaved != null && currentSaved.isGoogleAccount()) {
                                googleSignInHandle.trySilentSignIn(
                                    expectedEmail = currentSaved.email,
                                    onTokenReady = viewModel::loginWithGoogle,
                                    onFallback = viewModel::loginWithBiometric
                                )
                            } else {
                                viewModel.loginWithBiometric()
                            }
                        }

                        override fun onAuthenticationFailed() {
                            super.onAuthenticationFailed()
                            Toast.makeText(
                                context,
                                "Xác thực vân tay không khớp. Vui lòng thử lại",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(context.getString(R.string.login_saved_biometric_title))
                    .setSubtitle(context.getString(R.string.login_saved_biometric_subtitle))
                    .setNegativeButtonText(context.getString(R.string.login_saved_biometric_negative))
                    .setConfirmationRequired(false)
                    .build()

                prompt.authenticate(promptInfo)
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                Toast.makeText(
                    context,
                    "Thiết bị không hỗ trợ cảm biến sinh trắc học vân tay",
                    Toast.LENGTH_SHORT
                ).show()
            }

            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Toast.makeText(
                    context,
                    "Cảm biến sinh trắc học hiện đang bận hoặc không khả dụng",
                    Toast.LENGTH_SHORT
                ).show()
            }

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                Toast.makeText(
                    context,
                    "Thiết bị chưa cài đặt vân tay. Vui lòng thiết lập trong Cài đặt máy",
                    Toast.LENGTH_LONG
                ).show()
            }

            else -> {
                Toast.makeText(
                    context,
                    "Tính năng sinh trắc học tạm thời không khả dụng",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val account = uiState.savedAccount
    if (account != null) {
        LoginSavedScreen(
            account = account,
            password = uiState.password,
            passwordError = uiState.passwordError,
            isLoading = uiState.isLoading,
            onPasswordChange = viewModel::onPasswordChange,
            onPrimaryLoginClick = {
                if (account.isGoogleAccount()) {
                    performGoogleLogin()
                } else {
                    viewModel.loginWithPassword(
                        emptyPasswordError = context.getString(R.string.login_saved_password_empty)
                    )
                }
            },
            onBiometricClick = ::checkAndLaunchBiometric,
            onForgotPasswordClick = { showForgotPasswordDialog = true },
            onSwitchAccountClick = onSwitchToNormalLogin,
            onContactSupportClick = {
                Toast.makeText(
                    context,
                    "Trung tâm hỗ trợ Student Food: 1900 6868",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    } else {
        StudentAuthBackground {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    if (showBiometricDisabledDialog) {
        val isGoogle = uiState.savedAccount?.isGoogleAccount() == true
        val message = if (isGoogle) {
            "Tài khoản Google này chưa bật đăng nhập bằng vân tay.\n\nVui lòng chạm nút \"Tiếp tục với Google\" để vào app, sau đó kích hoạt tại mục: Hồ sơ cá nhân > Bảo mật & Đăng nhập > Đăng nhập bằng vân tay."
        } else {
            "Tài khoản này chưa bật tính năng đăng nhập bằng vân tay.\n\nVui lòng đăng nhập bằng mật khẩu, sau đó kích hoạt tại mục: Hồ sơ cá nhân > Bảo mật & Đăng nhập > Đăng nhập bằng vân tay."
        }
        AlertDialog(
            onDismissRequest = { showBiometricDisabledDialog = false },
            title = { Text("Chưa kích hoạt vân tay") },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = { showBiometricDisabledDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Đã hiểu", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showForgotPasswordDialog) {
        val masked = maskEmail(uiState.savedAccount?.email)
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Đặt lại mật khẩu") },
            text = {
                Text("Bạn có muốn gửi hướng dẫn đặt lại mật khẩu đến email $masked không?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        viewModel.sendPasswordResetEmail()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Gửi email", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForgotPasswordDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

/**
 * Stateless UI của màn hình Đăng nhập nhanh tài khoản đã lưu, dùng hoàn toàn [StudentTheme].
 */
@Composable
fun LoginSavedScreen(
    account: SavedAccountData,
    password: String,
    passwordError: String?,
    isLoading: Boolean,
    onPasswordChange: (String) -> Unit,
    onPrimaryLoginClick: () -> Unit,
    onBiometricClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSwitchAccountClick: () -> Unit,
    onContactSupportClick: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val focusManager = LocalFocusManager.current
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val isGoogle = account.isGoogleAccount()
    val displayName = account.fullName?.takeIf { it.isNotBlank() } ?: "Người dùng"
    val roleSubtitle = remember(account.role, account.universityName) {
        when (account.role) {
            User.Role.ADMIN -> "Quản trị viên hệ thống"
            User.Role.OWNER -> "Chủ quán đối tác"
            else -> {
                if (!account.universityName.isNullOrBlank()) {
                    "${account.universityName}"
                } else {
                    "Student"
                }
            }
        }
    }
    val maskedEmail = remember(account.email) { maskEmail(account.email) }
    val avatarModel = remember(account.avatarUrl) { resolveAvatarModel(context, account.avatarUrl) }
    val cardColor = MaterialTheme.colorScheme.surface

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
                    // Brand logo nằm trong card trắng, đồng bộ với LoginContent
                    StudentBrandLogo(fontSize = 42.sp)

                    StudentBrandSwoosh(width = 110.dp)

                    Spacer(modifier = Modifier.height(22.dp))

                    // Saved User Profile Card (kiểu ngang cũ: avatar trái + tên, trường, email phải)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = studentColors.brandSoftContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = avatarModel,
                                contentDescription = "Ảnh người dùng",
                                placeholder = painterResource(R.drawable.ic_user_bg),
                                error = painterResource(R.drawable.ic_user_bg),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = dimens.borderWidthM,
                                        color = studentColors.brandAccent,
                                        shape = CircleShape
                                    )
                                    .padding(1.5.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(dimens.spacingM))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = roleSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = maskedEmail,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = studentColors.brandText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Password section OR Google info card
                    if (isGoogle) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimens.radiusL),
                            color = studentColors.brandSoftContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_google),
                                    contentDescription = "Google",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(dimens.spacingSm))
                                Text(
                                    text = stringResource(R.string.login_saved_google_desc),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(18.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AuthInputField(
                                value = password,
                                onValueChange = onPasswordChange,
                                placeholder = "Nhập mật khẩu",
                                errorText = passwordError,
                                enabled = !isLoading,
                                leadingIconVector = Icons.Rounded.Key,
                                visualTransformation = if (passwordVisible) {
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
                                        onPrimaryLoginClick()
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
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = dimens.spacingS),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(dimens.radiusS))
                                        .clickable(enabled = !isLoading, onClick = onForgotPasswordClick)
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
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingL))

                    // Action Buttons: Primary Green Gradient CTA + Biometric Fingerprint
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isGoogle) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .alpha(if (!isLoading) 1f else 0.6f)
                                    .shadow(
                                        elevation = dimens.elevationXl,
                                        shape = CircleShape,
                                        ambientColor = studentColors.brandAccent.copy(alpha = 0.45f),
                                        spotColor = studentColors.brandAccent.copy(alpha = 0.45f)
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                studentColors.brandAccentLight,
                                                studentColors.brandAccent,
                                                studentColors.brandAccentDark
                                            )
                                        )
                                    )
                                    .clickable(enabled = !isLoading) {
                                        focusManager.clearFocus()
                                        onPrimaryLoginClick()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_google),
                                                contentDescription = "Google",
                                                tint = Color.Unspecified,
                                                modifier = Modifier.size(dimens.iconS)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(dimens.spacingS))
                                    Text(
                                        text = stringResource(R.string.login_saved_continue_with_google),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            StudentGradientButton(
                                text = stringResource(R.string.login_button),
                                enabled = !isLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    onPrimaryLoginClick()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.width(dimens.spacingM))

                        Surface(
                            onClick = onBiometricClick,
                            enabled = !isLoading,
                            modifier = Modifier
                                .size(52.dp)
                                .alpha(if (account.isBiometricEnabled) 1.0f else 0.55f),
                            shape = CircleShape,
                            color = cardColor,
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = studentColors.brandAccent
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_fingerprint),
                                    contentDescription = "Đăng nhập Sinh trắc học",
                                    tint = studentColors.brandAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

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

                    // Switch Account Button
                    StudentOutlinedPillButton(
                        text = stringResource(R.string.login_saved_switch_account),
                        leadingIcon = Icons.Rounded.SwitchAccount,
                        enabled = !isLoading,
                        onClick = onSwitchAccountClick
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingL))

                    // Contact Support Pill
                    Surface(
                        onClick = onContactSupportClick,
                        shape = CircleShape,
                        color = studentColors.brandSoftContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = dimens.spacingS
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_phone),
                                contentDescription = null,
                                tint = studentColors.brandAccent,
                                modifier = Modifier.size(dimens.iconS)
                            )
                            Spacer(modifier = Modifier.width(dimens.spacingXs))
                            Text(
                                text = stringResource(R.string.login_saved_contact_help),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(dimens.spacing2xs))
                            Text(
                                text = stringResource(R.string.login_saved_contact_support),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = studentColors.brandText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Footer Security Notice
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.login_saved_security_notice),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(dimens.spacing3xs))
                        Text(
                            text = "Điều khoản dịch vụ • Chính sách bảo mật",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = studentColors.brandText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(dimens.spacing3xs))
                        Text(
                            text = "Phiên bản 1.0.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alpha(0.6f)
                        )
                    }
                }
            }
        }

        if (isLoading) {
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

@Preview(showBackground = true, showSystemUi = true, name = "Saved Account - Password (Light)")
@Composable
private fun LoginSavedPasswordPreview() {
    val mockAccount = SavedAccountData().apply {
        fullName = "Nguyễn Văn A"
        email = "nguyenvana@fpt.edu.vn"
        role = User.Role.STUDENT
        universityName = "Đại học FPT"
        isGoogleAccount = false
        isBiometricEnabled = true
    }
    StudentTheme(darkTheme = false) {
        LoginSavedScreen(
            account = mockAccount,
            password = "",
            passwordError = null,
            isLoading = false,
            onPasswordChange = {},
            onPrimaryLoginClick = {},
            onBiometricClick = {},
            onForgotPasswordClick = {},
            onSwitchAccountClick = {},
            onContactSupportClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Saved Account - Password Error")
@Composable
private fun LoginSavedPasswordErrorPreview() {
    val mockAccount = SavedAccountData().apply {
        fullName = "Nguyễn Văn A"
        email = "nguyenvana@fpt.edu.vn"
        role = User.Role.STUDENT
        universityName = "Đại học FPT"
        isGoogleAccount = false
        isBiometricEnabled = false
    }
    StudentTheme(darkTheme = false) {
        LoginSavedScreen(
            account = mockAccount,
            password = "wrong",
            passwordError = "Mật khẩu không chính xác",
            isLoading = false,
            onPasswordChange = {},
            onPrimaryLoginClick = {},
            onBiometricClick = {},
            onForgotPasswordClick = {},
            onSwitchAccountClick = {},
            onContactSupportClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Saved Account - Google (Dark)")
@Composable
private fun LoginSavedGoogleDarkPreview() {
    val mockAccount = SavedAccountData().apply {
        fullName = "Trần Minh Anh"
        email = "minhanh@gmail.com"
        role = User.Role.STUDENT
        universityName = "ĐH Bách Khoa Hà Nội"
        isGoogleAccount = true
        isBiometricEnabled = false
    }
    StudentTheme(darkTheme = true) {
        LoginSavedScreen(
            account = mockAccount,
            password = "",
            passwordError = null,
            isLoading = false,
            onPasswordChange = {},
            onPrimaryLoginClick = {},
            onBiometricClick = {},
            onForgotPasswordClick = {},
            onSwitchAccountClick = {},
            onContactSupportClick = {}
        )
    }
}