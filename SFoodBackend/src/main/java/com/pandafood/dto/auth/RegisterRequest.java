package com.pandafood.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "verificationToken không được để trống.")
    private String verificationToken;

    @NotBlank(message = "Email không được để trống.")
    @Email(message = "Định dạng email không hợp lệ.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống.")
    @Size(min = 6, max = 64, message = "Mật khẩu phải từ 6 đến 64 ký tự.")
    private String password;

    @NotBlank(message = "Mật khẩu xác nhận không được để trống.")
    private String confirmPassword;

    @NotBlank(message = "Họ và tên không được để trống.")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự.")
    private String fullName;

    @Size(min = 4, max = 30, message = "Tên người dùng phải từ 4 đến 30 ký tự.")
    private String username;

    @NotBlank(message = "Vai trò không được để trống (STUDENT hoặc OWNER).")
    private String role;

    private String universityId;
}
