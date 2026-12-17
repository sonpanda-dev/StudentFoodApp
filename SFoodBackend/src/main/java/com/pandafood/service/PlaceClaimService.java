package com.pandafood.service;

import com.pandafood.common.PageResponse;
import com.pandafood.dto.owner.PlaceClaimRequest;
import com.pandafood.dto.owner.PlaceClaimResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceClaimService {

    private final OwnerService ownerService;

    public PlaceClaimResponse submitPlaceClaim(PlaceClaimRequest request, String currentUserId) {
        return ownerService.submitPlaceClaim(request, currentUserId);
    }

    public PlaceClaimResponse getMyLatestClaim(String currentUserId) {
        return ownerService.getMyLatestClaim(currentUserId);
    }

    public PageResponse<PlaceClaimResponse> getMyClaims(String currentUserId, Pageable pageable) {
        return ownerService.getMyClaims(currentUserId, pageable);
    }

    public PlaceClaimResponse getClaimDetail(Integer claimId, String currentUserId) {
        return ownerService.getClaimDetail(claimId, currentUserId);
    }

    public void cancelClaim(Integer claimId, String currentUserId) {
        ownerService.cancelClaim(claimId, currentUserId);
    }

    public PlaceClaimResponse resubmitClaim(Integer claimId, PlaceClaimRequest request, String currentUserId) {
        return ownerService.resubmitClaim(claimId, request, currentUserId);
    }
}
