package com.pandafood.dto.owner;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerProfileUpdateRequest {

    @Size(max = 100, message = "Tên người đại diện tối đa 100 ký tự")
    private String fullName;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String phone;

    @Size(max = 100, message = "Mã số giấy phép kinh doanh tối đa 100 ký tự")
    private String businessLicense;
}
