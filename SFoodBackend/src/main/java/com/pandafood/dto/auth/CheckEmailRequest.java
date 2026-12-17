package com.pandafood.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckEmailRequest {

    @NotBlank(message = "Định dạng email không hợp lệ hoặc không được để trống.")
    @Email(message = "Định dạng email không hợp lệ hoặc không được để trống.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    private String email;
}
