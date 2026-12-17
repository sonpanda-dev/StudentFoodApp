package com.example.studentfood.feature.auth.profilesetup

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.auth.AuthUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * UI State của bước xác thực mã OTP 6 chữ số qua email khi đăng ký.
 */
data class EmailOtpUiState(
    val email: String = "",
    val otp: String = "",
    val otpError: String? = null,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val resendSuccessTrigger: Int = 0
)

/**
 * UI State của form nhập thông tin cá nhân trong luồng hoàn thiện hồ sơ.
 */
data class PersonalInfoUiState(
    val fullName: String = "",
    val username: String = "",
    val bio: String = "",
    val birthDate: Long = 0L,
    val gender: String = "",
    val selectedAvatarUri: String = "",
    val isLoading: Boolean = false,
    val fullNameError: String? = null,
    val usernameError: String? = null,
    val dobError: String? = null,
    val genderError: String? = null
)

/**
 * ViewModel dùng chung ở mức Activity cho luồng xác thực OTP email & hoàn thiện hồ sơ sau đăng ký/đăng nhập.
 */
@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
    private val userRepository: UserRepository,
    private val storageDataSource: StorageDataSource
) : ViewModel() {

    enum class Step {
        VERIFY_EMAIL,
        SELECT_UNIVERSITY,
        PERSONAL_INFO,
        DONE,
        LOGOUT
    }

    private val _step = MutableStateFlow<Step?>(null)
    val step: StateFlow<Step?> = _step.asStateFlow()

    private val _emailOtpState = MutableStateFlow(EmailOtpUiState())
    val emailOtpState: StateFlow<EmailOtpUiState> = _emailOtpState.asStateFlow()

    private val _personalInfoState = MutableStateFlow(PersonalInfoUiState())
    val personalInfoState: StateFlow<PersonalInfoUiState> = _personalInfoState.asStateFlow()

    var user: User? = null
        private set

    private var pendingRegisterEmail: String = ""
    private var pendingRegisterPassword: String = ""

    fun hasPendingEmailRegistration(): Boolean =
        pendingRegisterEmail.isNotBlank() && pendingRegisterPassword.isNotBlank()

    fun startEmailOtpVerification(email: String, password: String) {
        pendingRegisterEmail = email.trim()
        pendingRegisterPassword = password
        _emailOtpState.value = EmailOtpUiState(
            email = pendingRegisterEmail,
            otp = "",
            otpError = null,
            isVerifying = false,
            isResending = false,
            resendSuccessTrigger = _emailOtpState.value.resendSuccessTrigger + 1
        )
        _step.value = Step.VERIFY_EMAIL
    }

    fun onOtpChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(OTP_LENGTH)
        _emailOtpState.update {
            it.copy(
                otp = digitsOnly,
                otpError = null
            )
        }
    }

    fun verifyOtpAndRegister(onSuccessToast: (String) -> Unit) {
        val state = _emailOtpState.value
        val email = pendingRegisterEmail.ifBlank { state.email }
        val password = pendingRegisterPassword
        val otp = state.otp.trim()

        if (otp.length != OTP_LENGTH) {
            _emailOtpState.update { it.copy(otpError = "Vui lòng nhập đủ 6 chữ số OTP") }
            return
        }
        if (email.isBlank() || password.isBlank()) {
            _emailOtpState.update {
                it.copy(otpError = "Phiên đăng ký đã hết hạn. Vui lòng quay lại nhập lại thông tin.")
            }
            return
        }

        _emailOtpState.update { it.copy(isVerifying = true, otpError = null) }

        viewModelScope.launch {
            try {
                val registeredUser = withContext(Dispatchers.IO) {
                    val verificationToken = authUseCases.verifyRegisterOtp(email, otp).await()
                    authUseCases.registerWithEmailPassword(email, password, verificationToken).await()
                }
                pendingRegisterEmail = ""
                pendingRegisterPassword = ""
                _emailOtpState.update { it.copy(isVerifying = false, otpError = null) }
                if (registeredUser.role == null) {
                    registeredUser.role = User.Role.STUDENT
                }
                this@ProfileSetupViewModel.user = registeredUser
                // Để trống fullName ban đầu khi mới tạo tài khoản để người dùng nhập tên thật
                syncPersonalInfoFromUser(registeredUser, clearAutoFullName = true)
                onSuccessToast("Xác thực email thành công! Hãy hoàn thiện hồ sơ của bạn.")
                _step.value = Step.PERSONAL_INFO
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Mã OTP không chính xác hoặc đã hết hạn."
                _emailOtpState.update {
                    it.copy(
                        isVerifying = false,
                        otpError = msg
                    )
                }
            }
        }
    }

    fun resendRegisterOtp(onToast: (String) -> Unit) {
        val email = pendingRegisterEmail.ifBlank { _emailOtpState.value.email }
        if (email.isBlank() || _emailOtpState.value.isResending) return

        _emailOtpState.update { it.copy(isResending = true, otpError = null) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.sendRegisterOtp(email).await()
                }
                _emailOtpState.update {
                    it.copy(
                        isResending = false,
                        otp = "",
                        otpError = null,
                        resendSuccessTrigger = it.resendSuccessTrigger + 1
                    )
                }
                onToast("Đã gửi lại mã OTP tới email của bạn.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Gửi lại mã OTP thất bại, vui lòng thử lại sau."
                _emailOtpState.update {
                    it.copy(
                        isResending = false,
                        otpError = msg
                    )
                }
                onToast(msg)
            }
        }
    }

    fun cancelEmailOtp() {
        pendingRegisterEmail = ""
        pendingRegisterPassword = ""
        _emailOtpState.value = EmailOtpUiState()
        _step.value = null
    }

    fun start(user: User, isEmailVerified: Boolean) {
        this.user = user
        syncPersonalInfoFromUser(user, clearAutoFullName = false)

        if (user.role == User.Role.ADMIN) {
            _step.value = Step.DONE
            return
        }

        if (user.role == null) {
            user.role = User.Role.STUDENT
        }

        if (!isEmailVerified) {
            _emailOtpState.value = EmailOtpUiState(email = user.email.orEmpty())
            _step.value = Step.VERIFY_EMAIL
            return
        }

        if (isProfileIncomplete(user)) {
            _step.value = Step.PERSONAL_INFO
            return
        }

        if (user.role == User.Role.STUDENT && !user.isUniversitySelected()) {
            _step.value = Step.SELECT_UNIVERSITY
            return
        }

        _step.value = Step.DONE
    }

    private fun syncPersonalInfoFromUser(user: User, clearAutoFullName: Boolean) {
        val emailPrefix = user.email?.substringBefore("@").orEmpty()
        val initialFullName = if (clearAutoFullName && user.fullName.equals(emailPrefix, ignoreCase = true)) {
            ""
        } else {
            user.fullName.orEmpty()
        }
        _personalInfoState.value = PersonalInfoUiState(
            fullName = initialFullName,
            username = user.username ?: emailPrefix,
            bio = user.bio.orEmpty(),
            birthDate = user.birthDate,
            gender = user.gender.orEmpty(),
            selectedAvatarUri = user.avatarUrl.orEmpty()
        )
    }

    private fun isProfileIncomplete(user: User?): Boolean {
        if (user == null) return true
        if (user.role == User.Role.ADMIN) return false
        return user.fullName.isNullOrBlank() ||
            user.username.isNullOrBlank() ||
            user.birthDate <= 0L ||
            user.gender.isNullOrBlank()
    }

    fun onFullNameChange(value: String) {
        _personalInfoState.update { it.copy(fullName = value, fullNameError = null) }
    }

    fun onUsernameChange(value: String) {
        _personalInfoState.update { it.copy(username = value, usernameError = null) }
    }

    fun onBioChange(value: String) {
        _personalInfoState.update { it.copy(bio = value) }
    }

    fun onBirthDateSelected(millis: Long) {
        _personalInfoState.update { it.copy(birthDate = millis, dobError = null) }
    }

    fun onGenderSelected(gender: String) {
        _personalInfoState.update { it.copy(gender = gender, genderError = null) }
    }

    fun onAvatarSelected(uri: String) {
        _personalInfoState.update { it.copy(selectedAvatarUri = uri) }
    }

    fun submitPersonalInfo() {
        val currentUser = user ?: return
        val form = _personalInfoState.value
        val fullName = form.fullName.trim()
        val username = form.username.trim()
        val bio = form.bio.trim()
        val birthDate = form.birthDate
        val gender = form.gender
        val selectedAvatarUri = form.selectedAvatarUri

        if (fullName.isBlank()) {
            _personalInfoState.update { it.copy(fullNameError = "Vui lòng nhập họ tên") }
            return
        }
        if (username.isBlank()) {
            _personalInfoState.update { it.copy(usernameError = "Vui lòng nhập tên tài khoản") }
            return
        }
        if (username.length !in 3..30) {
            _personalInfoState.update {
                it.copy(usernameError = "Tên tài khoản phải từ 3 đến 30 ký tự")
            }
            return
        }
        if (!username.matches(USERNAME_REGEX)) {
            _personalInfoState.update {
                it.copy(
                    usernameError = "Tên tài khoản chỉ được chứa chữ cái, số, dấu chấm hoặc gạch dưới"
                )
            }
            return
        }
        if (birthDate <= 0L) {
            _personalInfoState.update { it.copy(dobError = "Vui lòng chọn ngày sinh") }
            return
        }
        if (gender.isBlank()) {
            _personalInfoState.update { it.copy(genderError = "Vui lòng chọn giới tính") }
            return
        }

        _personalInfoState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val finalAvatarUrl = withContext(Dispatchers.IO) {
                    val isTaken = userRepository.isUsernameTaken(username, currentUser.userId).await()
                    if (isTaken) {
                        throw IllegalArgumentException("Tên tài khoản @$username đã có người sử dụng")
                    }
                    val avatarUrl = if (selectedAvatarUri.startsWith("content://") ||
                        selectedAvatarUri.startsWith("file://")
                    ) {
                        val path = "avatars/${currentUser.userId}_${System.currentTimeMillis()}.jpg"
                        storageDataSource.uploadImage(path, Uri.parse(selectedAvatarUri)).await()
                    } else {
                        selectedAvatarUri
                    }
                    userRepository.registerUsername(username, currentUser.userId).await()
                    avatarUrl
                }
                _personalInfoState.update { it.copy(isLoading = false) }
                saveUserData(
                    currentUser = currentUser,
                    fullName = fullName,
                    username = username,
                    avatarUrl = finalAvatarUrl,
                    bio = bio,
                    gender = gender,
                    birthDate = birthDate
                )
                advanceAfterPersonalInfo(currentUser)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _personalInfoState.update { it.copy(isLoading = false) }
                if (e is IllegalArgumentException) {
                    _personalInfoState.update { it.copy(usernameError = e.message) }
                } else {
                    Log.e(TAG, "Lỗi tải ảnh đại diện lên R2 hoặc lưu hồ sơ: ${e.message}", e)
                    val safeAvatarUrl = selectedAvatarUri.takeIf {
                        it.startsWith("http://") || it.startsWith("https://")
                    }
                    saveUserData(
                        currentUser = currentUser,
                        fullName = fullName,
                        username = username,
                        avatarUrl = safeAvatarUrl,
                        bio = bio,
                        gender = gender,
                        birthDate = birthDate
                    )
                    advanceAfterPersonalInfo(currentUser)
                }
            }
        }
    }

    private fun saveUserData(
        currentUser: User,
        fullName: String,
        username: String,
        avatarUrl: String?,
        bio: String,
        gender: String,
        birthDate: Long
    ) {
        currentUser.fullName = fullName
        currentUser.username = username
        if (!avatarUrl.isNullOrEmpty()) {
            currentUser.avatarUrl = avatarUrl
        }
        currentUser.bio = bio
        currentUser.gender = gender
        currentUser.birthDate = birthDate

        if (currentUser.role == User.Role.STUDENT) {
            val sp = currentUser.requireStudentProfile()
            sp.userId = currentUser.userId
            if (sp.university.isNullOrEmpty() && currentUser.universityName != null) {
                sp.university = currentUser.universityName
            }
        }

        userRepository.saveUserSession(currentUser)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    userRepository.updateProfile(currentUser).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Error updating profile: ${err.message}")
            }
        }
    }

    private fun advanceAfterPersonalInfo(currentUser: User) {
        if (currentUser.role == User.Role.STUDENT && !currentUser.isUniversitySelected()) {
            _step.value = Step.SELECT_UNIVERSITY
        } else {
            _step.value = Step.DONE
        }
    }

    fun onUniversitySelected(updatedUser: User) {
        if (user == null) {
            start(updatedUser, isEmailVerified = true)
        }
        user?.apply {
            setUniversityId(updatedUser.getUniversityId())
            universityName = updatedUser.universityName
            universityShortName = updatedUser.universityShortName
            avatarUrl = updatedUser.avatarUrl
            setUniversitySelected(true)
            if (role == User.Role.STUDENT) {
                requireStudentProfile().university = updatedUser.universityName
            }
        }
        _step.value = Step.DONE
    }

    fun goTo(next: Step) {
        _step.value = next
    }

    fun reset() {
        user = null
        pendingRegisterEmail = ""
        pendingRegisterPassword = ""
        _step.value = null
        _emailOtpState.value = EmailOtpUiState()
        _personalInfoState.value = PersonalInfoUiState()
    }

    companion object {
        private const val TAG = "ProfileSetupVM"
        private const val OTP_LENGTH = 6
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_.]+$")
    }
}
