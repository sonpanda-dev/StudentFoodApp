package com.example.studentfood.data.remote.datasource;

import com.example.studentfood.data.remote.api.PromotionApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class PromotionRemoteDataSource {

    private final PromotionApiService promotionApiService;

    @Inject
    public PromotionRemoteDataSource(PromotionApiService promotionApiService) {
        this.promotionApiService = promotionApiService;
    }

    public Single<List<Map<String, Object>>> getRestaurantPromotions(String placeId, boolean activeOnly) {
        return promotionApiService.getRestaurantPromotions(placeId, activeOnly)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData()
                        : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getActivePromotions(String universityId, int limit) {
        return promotionApiService.getActivePromotions(universityId, limit)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData()
                        : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Map<String, Object>> createPromotion(String placeId, Map<String, Object> request) {
        return promotionApiService.createPromotion(placeId, request)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null)
                            ? res.getMessage()
                            : "Không thể đăng thông báo ưu đãi";
                    throw new RuntimeException(msg);
                });
    }

    public Single<Map<String, Object>> updatePromotionStatus(String promoId, boolean isActive) {
        Map<String, Object> body = Collections.singletonMap("isActive", isActive);
        return promotionApiService.updatePromotionStatus(promoId, body)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null)
                            ? res.getMessage()
                            : "Không thể cập nhật trạng thái ưu đãi";
                    throw new RuntimeException(msg);
                });
    }

    public Single<Boolean> deletePromotion(String promoId) {
        return promotionApiService.deletePromotion(promoId)
                .map(res -> res != null && res.isSuccess());
    }

    public Single<Map<String, Object>> toggleSavePromotion(String promoId) {
        return promotionApiService.toggleSavePromotion(promoId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null)
                            ? res.getMessage()
                            : "Không thể lưu ưu đãi";
                    throw new RuntimeException(msg);
                });
    }

    public Single<Map<String, Object>> votePromotion(String promoId, String voteType) {
        Map<String, String> body = Collections.singletonMap("voteType", voteType);
        return promotionApiService.votePromotion(promoId, body)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null)
                            ? res.getMessage()
                            : "Không thể gửi xác nhận";
                    throw new RuntimeException(msg);
                });
    }

    public Single<List<Map<String, Object>>> getMySavedPromotions() {
        return promotionApiService.getMySavedPromotions()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData()
                        : Collections.<Map<String, Object>>emptyList());
    }

    public Single<Boolean> checkPromoCodeAvailable(String placeId, String promoCode) {
        return promotionApiService.checkPromoCode(placeId, promoCode)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        Object avail = res.getData().get("isAvailable");
                        if (avail instanceof Boolean) return (Boolean) avail;
                        return !"true".equalsIgnoreCase(String.valueOf(res.getData().get("isDuplicate")));
                    }
                    return true;
                });
    }
}
