package com.pandafood.dto.owner;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationChangeRequestResponse {

    private Integer claimId;
    private String placeId;
    private String placeName;
    private String oldAddress;
    private String newAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String reason;
    private List<String> proofImages;
    private String status; // PENDING, APPROVED, REJECTED
    private String rejectReason;
    private Instant createdAt;
    private Instant updatedAt;
}
