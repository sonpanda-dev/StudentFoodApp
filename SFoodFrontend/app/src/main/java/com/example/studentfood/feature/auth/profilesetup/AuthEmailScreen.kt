package com.example.studentfood.feature.auth.profilesetup

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAuthBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentBrandSwoosh
import com.example.studentfood.core.ui.theme.StudentFloatingCard
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentOutlinedPillButton
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.auth.common.maskEmail
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun AuthEmailScreen(
    viewModel: ProfileSetupViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val otpState by viewModel.emailOtpState.collectAsState()

    var resendCountdown by remember { mutableLongStateOf(60L) }
    var showResendLink by remember { mutableStateOf(false) }

    val rawEmail = otpState.email.ifBlank { viewModel.user?.email.orEmpty() }
    val maskedEmail = remember(rawEmail) {
        maskEmail(rawEmail, visiblePrefixChars = 2)
    }

    BackHandler(onBack = onDismiss)

    LaunchedEffect(otpState.resendSuccessTrigger) {
        resendCountdown = 60L
        showResendLink = false
        while (resendCountdown > 0L) {
            delay(1000L)
            resendCountdown--
        }
        showResendLink = true
    }

    AuthEmailContent(
        uiState = otpState,
        maskedEmail = maskedEmail,
        showResendLink = showResendLink,
        resendCountdown = resendCountdown,
        onOtpChange = viewModel::onOtpChange,
        onVerifyClick = {
            viewModel.verifyOtpAndRegister { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        },
        onOpenEmailApp = {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_EMAIL)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "Không tìm thấy ứng dụng Email trên thiết bị",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onResendOtp = {
            viewModel.resendRegisterOtp { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        },
        onBackClick = onDismiss
    )
}

@Composable
private fun AuthEmailContent(
    uiState: EmailOtpUiState,
    maskedEmail: String,
    showResendLink: Boolean,
    resendCountdown: Long,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onOpenEmailApp: () -> Unit,
    onResendOtp: () -> Unit,
    onBackClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val focusManager = LocalFocusManager.current
    val isBusy = uiState.isVerifying || uiState.isResending

    StudentAuthBackground(blockUnderlyingTouches = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. FLOATING CARD CĂN GIỮA MÀN HÌNH
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 64.dp, bottom = dimens.spacing2xl),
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
                        // Brand logo đồng bộ với LoginContent & LoginSavedScreen
                        StudentBrandLogo(fontSize = 42.sp)

                        StudentBrandSwoosh(width = 110.dp)

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Xác thực Email",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(dimens.spacingS))

                        // Email pill kèm icon phong bì nhỏ
                        Surface(
                            shape = CircleShape,
                            color = studentColors.brandSoftContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = dimens.spacingXs
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = studentColors.brandAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = maskedEmail,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = studentColors.brandText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimens.spacingM))

                        Text(
                            text = "Nhập mã OTP 6 chữ số đã được gửi tới email của bạn để hoàn tất xác thực và tạo tài khoản.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            ),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(dimens.spacingXl))

                        // 6-digit OTP input boxes
                        OtpCodeInputRow(
                            otp = uiState.otp,
                            hasError = uiState.otpError != null,
                            enabled = !isBusy,
                            onOtpChange = onOtpChange,
                            onDone = {
                                focusManager.clearFocus()
                                onVerifyClick()
                            }
                        )

                        if (uiState.otpError != null) {
                            Spacer(modifier = Modifier.height(dimens.spacingS))
                            Text(
                                text = uiState.otpError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(dimens.spacingXl))

                        StudentGradientButton(
                            text = "Xác thực & Tạo tài khoản",
                            enabled = uiState.otp.length == 6 && !isBusy,
                            isLoading = uiState.isVerifying,
                            showTrailingChevron = false,
                            onClick = {
                                focusManager.clearFocus()
                                onVerifyClick()
                            }
                        )

                        Spacer(modifier = Modifier.height(dimens.spacingM))

                        // Gửi lại mã OTP / Đếm ngược dạng text thoáng
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (showResendLink) {
                                TextButton(
                                    onClick = onResendOtp,
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = studentColors.brandText
                                    )
                                ) {
                                    if (uiState.isResending) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = dimens.borderWidthM,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(dimens.spacing2xs))
                                        Text(
                                            text = "Gửi lại mã OTP",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            } else {
                                val formattedTime = String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    resendCountdown / 60,
                                    resendCountdown % 60
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        append("Gửi lại mã sau ")
                                        withStyle(
                                            SpanStyle(
                                                color = studentColors.brandText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append(formattedTime)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimens.spacingS))

                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            thickness = dimens.dividerHeight,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Spacer(modifier = Modifier.height(dimens.spacingL))

                        // Nút Mở ứng dụng Email dạng outlined pill đồng bộ toàn bộ Auth
                        StudentOutlinedPillButton(
                            text = "Mở ứng dụng Email",
                            leadingIcon = Icons.Rounded.MailOutline,
                            enabled = !isBusy,
                            onClick = onOpenEmailApp
                        )
                    }
                }
            }

            // 2. NÚT QUAY LẠI DẠNG PILL TRẮNG NỔI Ở GÓC TRÊN TRÁI
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidthChat)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = dimens.spacingXl, vertical = dimens.spacingS),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    onClick = onBackClick,
                    enabled = !isBusy,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_left),
                            contentDescription = "Quay lại",
                            tint = studentColors.brandText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quay lại",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = studentColors.brandText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OtpCodeInputRow(
    otp: String,
    hasError: Boolean,
    enabled: Boolean,
    onOtpChange: (String) -> Unit,
    onDone: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isInputFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "otp_cursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "otp_cursor_alpha"
    )

    BasicTextField(
        value = otp,
        onValueChange = onOtpChange,
        enabled = enabled,
        singleLine = true,
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                repeat(6) { index ->
                    val char = otp.getOrNull(index)?.toString().orEmpty()
                    val isFilled = char.isNotEmpty()
                    val isActiveCell = !isFilled && index == otp.length && otp.length < 6

                    val borderColor = when {
                        hasError -> MaterialTheme.colorScheme.error
                        isActiveCell -> studentColors.brandAccent
                        isFilled -> MaterialTheme.colorScheme.outlineVariant
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    }
                    val borderWidth = when {
                        hasError -> 1.5.dp
                        isActiveCell -> 2.dp
                        else -> 1.dp
                    }
                    val bgColor = when {
                        isActiveCell -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(dimens.radiusM))
                            .background(bgColor)
                            .border(
                                width = borderWidth,
                                color = borderColor,
                                shape = RoundedCornerShape(dimens.radiusM)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isFilled -> {
                                Text(
                                    text = char,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }

                            isActiveCell && isInputFocused -> {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(22.dp)
                                        .alpha(cursorAlpha)
                                        .background(
                                            color = studentColors.brandAccent,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Verify Email OTP - Countdown (Light)")
@Composable
private fun AuthEmailCountdownPreview() {
    StudentTheme(darkTheme = false) {
        AuthEmailContent(
            uiState = EmailOtpUiState(
                email = "student@fpt.edu.vn",
                otp = "1234"
            ),
            maskedEmail = "st***@fpt.edu.vn",
            showResendLink = false,
            resendCountdown = 45L,
            onOtpChange = {},
            onVerifyClick = {},
            onOpenEmailApp = {},
            onResendOtp = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Verify Email OTP - Error (Dark)")
@Composable
private fun AuthEmailResendDarkPreview() {
    StudentTheme(darkTheme = true) {
        AuthEmailContent(
            uiState = EmailOtpUiState(
                email = "student@fpt.edu.vn",
                otp = "123456",
                otpError = "Mã OTP không chính xác. Bạn còn 4 lần thử."
            ),
            maskedEmail = "st***@fpt.edu.vn",
            showResendLink = true,
            resendCountdown = 0L,
            onOtpChange = {},
            onVerifyClick = {},
            onOpenEmailApp = {},
            onResendOtp = {},
            onBackClick = {}
        )
    }
}