@file:Suppress("DEPRECATION")

package com.example.studentfood.feature.auth.login

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.studentfood.R
import com.example.studentfood.feature.auth.common.findFragmentActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException

private const val TAG = "GoogleSignInHandler"

/**
 * Wrapper quản lý luồng Google Sign-In (chọn tài khoản & silent sign-in) trong Compose.
 */
class GoogleSignInHandle(
    private val client: GoogleSignInClient?,
    private val launchInteractiveIntent: (GoogleSignInClient) -> Unit,
    private val onError: (String) -> Unit
) {
    /**
     * Đăng xuất tài khoản Google hiện tại để luôn hiện hộp thoại chọn tài khoản.
     */
    fun launchInteractiveSignIn() {
        val currentClient = client ?: run {
            onError("Không thể khởi tạo Google Sign-In")
            return
        }
        currentClient.signOut().addOnCompleteListener {
            launchInteractiveIntent(currentClient)
        }
    }

    /**
     * Thử làm mới phiên Google ngầm (cho tài khoản đã lưu); nếu email khớp & có token sẽ trả về ngay,
     * ngược lại gọi [onFallback].
     */
    fun trySilentSignIn(
        expectedEmail: String?,
        onTokenReady: (String) -> Unit,
        onFallback: () -> Unit
    ) {
        val currentClient = client ?: run {
            onFallback()
            return
        }
        currentClient.silentSignIn()
            .addOnSuccessListener { account ->
                val idToken = account?.idToken
                val emailMatches = expectedEmail.isNullOrEmpty() ||
                    (account?.email != null && expectedEmail.equals(account.email, ignoreCase = true))
                if (!idToken.isNullOrEmpty() && emailMatches) {
                    onTokenReady(idToken)
                } else {
                    onFallback()
                }
            }
            .addOnFailureListener {
                onFallback()
            }
    }
}

@Composable
fun rememberGoogleSignInHandle(
    onIdTokenReceived: (String) -> Unit,
    onError: (String) -> Unit
): GoogleSignInHandle {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }

    val client = remember(context, activity) {
        val host = activity ?: return@remember null
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(host, gso)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (data == null) {
            if (result.resultCode != Activity.RESULT_CANCELED) {
                Log.e(TAG, "Google Sign-In returned no result data; resultCode=${result.resultCode}")
                onError("Google Sign-In không trả về kết quả.")
            }
            return@rememberLauncherForActivityResult
        }

        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken.isNullOrEmpty()) {
                Log.e(TAG, "Google account result did not contain an ID token. Check default_web_client_id.")
                onError("Không nhận được Google ID token. Kiểm tra cấu hình OAuth của ứng dụng.")
                return@rememberLauncherForActivityResult
            }
            onIdTokenReceived(idToken)
        } catch (e: ApiException) {
            if (e.statusCode != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                Log.e(TAG, "Google account selection failed; statusCode=${e.statusCode}", e)
                val errorMsg = buildString {
                    append("Google Sign-In lỗi (${e.statusCode})")
                    when (e.statusCode) {
                        10 -> append(": DEVELOPER_ERROR. Vui lòng thêm mã SHA-1 của máy vào Firebase Console.")
                        12500 -> append(": Lỗi tài khoản hoặc dịch vụ Google Play Services.")
                        GoogleSignInStatusCodes.NETWORK_ERROR -> append(": Lỗi kết nối mạng Google.")
                        else -> if (e.message != null) append(": ${e.message}")
                    }
                }
                onError(errorMsg)
            }
        }
    }

    return remember(client, launcher, onError) {
        GoogleSignInHandle(
            client = client,
            launchInteractiveIntent = { c -> launcher.launch(c.signInIntent) },
            onError = onError
        )
    }
}
