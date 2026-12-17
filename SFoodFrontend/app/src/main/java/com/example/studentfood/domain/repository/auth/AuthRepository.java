package com.example.studentfood.domain.repository.auth;

import com.example.studentfood.domain.model.user.User;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface AuthRepository {

    /**
     * Lấy thông tin User hiện tại từ Session.
     * @param forceRefresh Nếu true, sẽ ép Firebase refresh token để lấy Custom Claims mới nhất.
     */
    Single<User> getCurrentUser(boolean forceRefresh);

    /**
     * Đăng nhập bằng Email và Mật khẩu.
     */
    Single<User> loginWithEmailPassword(String email, String password);

    /**
     * Gửi mã OTP 6 chữ số qua email trước khi đăng ký tài khoản.
     */
    Completable sendRegisterOtp(String email);

    /**
     * Xác thực mã OTP 6 chữ số và nhận verificationToken từ backend.
     */
    Single<String> verifyRegisterOtp(String email, String otp);

    /**
     * Đăng ký tài khoản mới bằng Email và Mật khẩu.
     */
    Single<User> registerWithEmailPassword(String email, String password);

    /**
     * Đăng ký tài khoản mới bằng Email, Mật khẩu và verificationToken đã xác thực OTP.
     */
    Single<User> registerWithEmailPassword(String email, String password, String verificationToken);

    /**
     * Gửi email đặt lại mật khẩu.
     */
    Completable sendPasswordResetEmail(String email);

    /**
     * Đăng nhập bằng Google Credential.
     */
    Single<User> signInWithGoogle(String idToken);

    /**
     * Làm mới phiên đăng nhập bằng Refresh Token hiện lưu.
     */
    Single<User> refreshSession();

    /**
     * Đăng xuất khỏi hệ thống và xóa session local.
     */
    Completable logout();
}
