package com.pandafood.dto.owner;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDeleteRequest {

    @Size(max = 1000, message = "Lý do xóa quán tối đa 1000 ký tự")
    private String reason;
}
