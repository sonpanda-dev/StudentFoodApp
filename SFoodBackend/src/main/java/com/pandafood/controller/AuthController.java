package com.pandafood.controller;

import com.pandafood.service.*;
import com.pandafood.common.ApiResponse;
import com.pandafood.dto.auth.*;

import com.pandafood.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Module 1: Authentication & Identity Management", description = "Quản lý toàn bộ vòng đời định danh và xác thực người dùng")
public class AuthController {

    private final AuthService authService;

    // API 1: Kiểm tra email hợp lệ
    @PostMapping("/check-email")
    @Operation(summary = "API 1: Kiểm tra định dạng và tình trạng tồn tại của email")
    public ResponseEntity<ApiResponse<CheckEmailResponse>> checkEmail(
            @Valid @RequestBody CheckEmailRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = getClientIp(servletRequest);
        CheckEmailResponse response = authService.checkEmail(request, clientIp);
        String message = Boolean.TRUE.equals(response.getIsExists()) 
                ? "Email đã được đăng ký trong hệ thống." 
                : "Email hợp lệ và có thể sử dụng để đăng ký.";
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    // API 2: Gửi mã OTP xác thực đăng ký
    @PostMapping({"/register/send-otp", "/send-otp"})
    @Operation(summary = "API 2: Gửi mã OTP 6 chữ số qua email để xác thực đăng ký")
    public ResponseEntity<ApiResponse<SendOtpResponse>> sendRegisterOtp(
            @Valid @RequestBody SendOtpRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = getClientIp(servletRequest);
        SendOtpResponse response = authService.sendRegisterOtp(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Mã OTP đã được gửi tới email của bạn.", response));
    }

    // API 3: Xác thực mã OTP
    @PostMapping("/verify-otp")
    @Operation(summary = "API 3: Xác thực mã OTP và cấp verificationToken")
    public ResponseEntity<ApiResponse<VerifyOtpResponse>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {
        VerifyOtpResponse response = authService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Xác thực email thành công.", response));
    }

    // API 4: Đăng ký tài khoản
    @PostMapping("/register")
    @Operation(summary = "API 4: Tạo tài khoản mới bằng verificationToken")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Đăng ký tài khoản thành công.", response));
    }

    // API 5: Đăng nhập bằng email và mật khẩu
    @PostMapping("/login")
    @Operation(summary = "API 5: Đăng nhập hệ thống bằng email và mật khẩu")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = getClientIp(servletRequest);
        LoginResponse response = authService.login(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công.", response));
    }

    // API 6: Đăng nhập bằng Google
    @PostMapping({"/google", "/google-login"})
    @Operation(summary = "API 6: Đăng nhập bằng Google ID Token hoặc Access Token (hỗ trợ Account Linking)")
    public ResponseEntity<ApiResponse<GoogleLoginResponse>> loginGoogle(
            @Valid @RequestBody GoogleLoginRequest request
    ) {
        GoogleLoginResponse response = authService.loginGoogle(request);
        HttpStatus status = Boolean.TRUE.equals(response.getIsNewUser()) ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.success("Đăng nhập Google thành công.", response));
    }

    // API 6B: Đăng nhập bằng Facebook
    @PostMapping({"/facebook", "/facebook-login"})
    @Operation(summary = "API 6B: Đăng nhập bằng Facebook Access Token (hỗ trợ Account Linking)")
    public ResponseEntity<ApiResponse<GoogleLoginResponse>> loginFacebook(
            @Valid @RequestBody FacebookLoginRequest request
    ) {
        GoogleLoginResponse response = authService.loginFacebook(request);
        HttpStatus status = Boolean.TRUE.equals(response.getIsNewUser()) ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.success("Đăng nhập Facebook thành công.", response));
    }

    // API 7: Lấy thông tin người dùng hiện tại
    @GetMapping("/me")
    @Operation(summary = "API 7: Lấy thông tin cá nhân và quyền hạn từ Bearer Token")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        UserProfileResponse response = authService.getCurrentUser(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin người dùng thành công.", response));
    }

    // API 8: Làm mới Access Token
    @PostMapping("/refresh-token")
    @Operation(summary = "API 8: Cấp phát cặp Token mới theo cơ chế Refresh Token Rotation")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        RefreshTokenResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Làm mới token thành công.", response));
    }

    // API 9: Đổi mật khẩu
    @PostMapping("/change-password")
    @Operation(summary = "API 9: Đổi mật khẩu cho người dùng đang đăng nhập")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công. Vui lòng đăng nhập lại.", null));
    }

    // API 10: Quên mật khẩu
    @PostMapping("/forgot-password")
    @Operation(summary = "API 10: Yêu cầu mã OTP khôi phục mật khẩu qua email")
    public ResponseEntity<ApiResponse<SendOtpResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = getClientIp(servletRequest);
        SendOtpResponse response = authService.forgotPassword(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Nếu email tồn tại trong hệ thống, mã khôi phục mật khẩu đã được gửi.", response));
    }

    // API 11: Đặt lại mật khẩu
    @PostMapping("/reset-password")
    @Operation(summary = "API 11: Xác thực OTP và đặt lại mật khẩu mới")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Đặt lại mật khẩu thành công. Vui lòng đăng nhập bằng mật khẩu mới.", null));
    }

    // API 12: Đăng xuất
    @PostMapping("/logout")
    @Operation(summary = "API 12: Đăng xuất khỏi thiết bị hiện tại (thu hồi Refresh Token)")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LogoutRequest request,
            HttpServletRequest servletRequest
    ) {
        String accessToken = extractBearerToken(servletRequest);
        authService.logout(userDetails.getUserId(), accessToken, request);
        return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công.", null));
    }

    // API 13: Đăng xuất khỏi tất cả thiết bị
    @PostMapping("/logout-all")
    @Operation(summary = "API 13: Đăng xuất và thu hồi phiên trên toàn bộ thiết bị")
    public ResponseEntity<ApiResponse<LogoutAllResponse>> logoutAll(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest servletRequest
    ) {
        String accessToken = extractBearerToken(servletRequest);
        LogoutAllResponse response = authService.logoutAll(userDetails.getUserId(), accessToken);
        return ResponseEntity.ok(ApiResponse.success("Đã đăng xuất khỏi tất cả thiết bị.", response));
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xfHeader)) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
