package com.pandafood.dto.owner;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceClaimRequest {

    @NotBlank(message = "Mã quán ăn không được để trống")
    private String placeId;

    private String placeName;

    private String address;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String phone;

    private String proofImage;

    private List<String> proofImages;

    private String licenseUrl;

    private String idCardUrl;

    private String facadePhotoUrl;

    private String note;

    @Size(max = 2000, message = "Ghi chú bổ sung tối đa 2000 ký tự")
    private String additionalNotes;

    public String getEffectiveProofImage() {
        if (proofImage != null && !proofImage.isBlank()) return proofImage.trim();
        if (licenseUrl != null && !licenseUrl.isBlank()) return licenseUrl.trim();
        return "";
    }

    public List<String> getEffectiveProofImages() {
        if (proofImages != null && !proofImages.isEmpty()) {
            return proofImages.stream()
                    .filter(s -> s != null && !s.isBlank())
                    .map(String::trim)
                    .toList();
        }
        String single = getEffectiveProofImage();
        if (!single.isBlank()) {
            return List.of(single);
        }
        return List.of();
    }

    public String getEffectiveNote() {
        if (note != null && !note.isBlank()) return note.trim();
        if (additionalNotes != null && !additionalNotes.isBlank()) return additionalNotes.trim();
        return null;
    }
}
