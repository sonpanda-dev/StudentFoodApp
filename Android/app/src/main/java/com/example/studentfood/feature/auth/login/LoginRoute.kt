package com.example.studentfood.feature.auth.login

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.studentfood.feature.auth.profilesetup.AuthEmailScreen
import com.example.studentfood.feature.auth.profilesetup.AuthPersonalInfoScreen
import com.google.firebase.auth.FirebaseAuth

/**
 * Stateful Route kết nối [LoginViewModel], [ProfileSetupViewModel], Google Sign-In và điều hướng.
 */
@Composable
fun LoginRoute(
    loginViewModel: LoginViewModel,
    profileSetupViewModel: ProfileSetupViewModel,
    initialRegisterMode: Boolean = false,
    onNavigateToSelectUniversity: () -> Unit,
    onNavigateToRoleHome: (User.Role?) -> Unit
) {
    val context = LocalContext.current
    val uiState by loginViewModel.uiState.collectAsState()
    val profileStep by profileSetupViewModel.step.collectAsState()

    val googleSignInHandle = rememberGoogleSignInHandle(
        onIdTokenReceived = loginViewModel::signInWithGoogle,
        onError = { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    )

    LaunchedEffect(initialRegisterMode) {
        loginViewModel.initialize(initialRegisterMode)
    }

    // Lắng nghe sự kiện một lần từ LoginViewModel
    LaunchedEffect(loginViewModel) {
        loginViewModel.events.collect { event ->
            when (event) {
                is LoginEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is LoginEvent.RequireEmailOtp -> {
                    profileSetupViewModel.startEmailOtpVerification(
                        email = event.email,
                        password = event.password
                    )
                }

                is LoginEvent.AuthSuccess -> {
                    handleAuthSuccess(
                        user = event.user,
                        fromRegister = event.fromRegister,
                        profileSetupViewModel = profileSetupViewModel,
                        onNavigateToRoleHome = onNavigateToRoleHome
                    )
                }
            }
        }
    }

    // Xử lý chuyển bước trong luồng hoàn thiện hồ sơ
    LaunchedEffect(profileStep) {
        val currentUser = profileSetupViewModel.user
        if (currentUser != null && currentUser.role == User.Role.ADMIN) {
            if (profileStep != null && profileStep != ProfileSetupViewModel.Step.DONE) {
                profileSetupViewModel.goTo(ProfileSetupViewModel.Step.DONE)
            }
            return@LaunchedEffect
        }

        when (profileStep) {
            ProfileSetupViewModel.Step.SELECT_UNIVERSITY -> {
                if (currentUser != null && !currentUser.isUniversitySelected()) {
                    onNavigateToSelectUniversity()
                }
            }

            ProfileSetupViewModel.Step.DONE -> {
                val setupUser = profileSetupViewModel.user
                if (setupUser != null) {
                    loginViewModel.completeUserProfile(setupUser)
                }
                profileSetupViewModel.reset()
            }

            ProfileSetupViewModel.Step.LOGOUT -> {
                profileSetupViewModel.reset()
                loginViewModel.logout()
            }

            else -> Unit
        }
    }

    LoginContent(
        uiState = uiState,
        onModeChange = loginViewModel::onModeChange,
        onEmailChange = loginViewModel::onEmailChange,
        onPasswordChange = loginViewModel::onPasswordChange,
        onConfirmPasswordChange = loginViewModel::onConfirmPasswordChange,
        onSubmit = loginViewModel::submitAuth,
        onForgotPassword = loginViewModel::submitForgotPassword,
        onGoogleClick = googleSignInHandle::launchInteractiveSignIn,
        onFacebookClick = {
            Toast.makeText(
                context,
                "Đăng nhập bằng Facebook đang được cập nhật",
                Toast.LENGTH_SHORT
            ).show()
        },
        onGuestClick = { onNavigateToRoleHome(null) }
    )

    when (profileStep) {
        ProfileSetupViewModel.Step.VERIFY_EMAIL -> {
            AuthEmailScreen(
                viewModel = profileSetupViewModel,
                onDismiss = {
                    if (profileSetupViewModel.hasPendingEmailRegistration()) {
                        profileSetupViewModel.cancelEmailOtp()
                    } else {
                        profileSetupViewModel.goTo(ProfileSetupViewModel.Step.LOGOUT)
                    }
                }
            )
        }

        ProfileSetupViewModel.Step.PERSONAL_INFO -> {
            AuthPersonalInfoScreen(
                viewModel = profileSetupViewModel,
                onDismiss = { profileSetupViewModel.goTo(ProfileSetupViewModel.Step.LOGOUT) }
            )
        }

        else -> Unit
    }
}

private fun handleAuthSuccess(
    user: User?,
    fromRegister: Boolean,
    profileSetupViewModel: ProfileSetupViewModel,
    onNavigateToRoleHome: (User.Role?) -> Unit
) {
    if (user == null) {
        onNavigateToRoleHome(User.Role.STUDENT)
        return
    }

    if (user.role == User.Role.ADMIN) {
        profileSetupViewModel.reset()
        onNavigateToRoleHome(User.Role.ADMIN)
        return
    }

    val fbUser = FirebaseAuth.getInstance().currentUser
    val isEmailVerified = (fbUser != null && fbUser.isEmailVerified) ||
        (user.status != null && user.status == User.Status.ACTIVE)

    if (user.role == null) {
        user.role = User.Role.STUDENT
    }

    if (fromRegister) {
        profileSetupViewModel.start(user, isEmailVerified)
    } else if (user.role == User.Role.STUDENT) {
        if (user.isUniversitySelected()) {
            profileSetupViewModel.reset()
            onNavigateToRoleHome(User.Role.STUDENT)
        } else {
            profileSetupViewModel.start(user, isEmailVerified)
        }
    } else {
        profileSetupViewModel.reset()
        onNavigateToRoleHome(user.role)
    }
}
