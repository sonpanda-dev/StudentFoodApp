package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.model.place.Review;
import com.example.studentfood.feature.place.place_detail.review.ReviewStructuredMeta;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReviewBackendMapper {

    public static Review toDomain(Map<String, Object> dto) {
        if (dto == null) return null;

        Review review = new Review();
        String reviewId = DtoMapUtils.str(dto, "reviewId");
        review.reviewId = reviewId;
        review.targetId = DtoMapUtils.str(dto, "placeId");
        review.targetType = Review.TargetType.PLACE;

        Map<String, Object> author = DtoMapUtils.subMap(dto, "author");
        String userId = author != null ? DtoMapUtils.str(author, "userId") : null;
        if (userId == null) userId = DtoMapUtils.str(dto, "userId");
        review.userId = userId;

        String userFullName = author != null ? DtoMapUtils.str(author, "fullName") : null;
        if (userFullName == null) userFullName = DtoMapUtils.str(dto, "userFullName");
        review.authorName = userFullName != null ? userFullName : DtoMapUtils.str(dto, "username");

        String userAvatar = author != null ? DtoMapUtils.str(author, "avatarUrl") : null;
        if (userAvatar == null) userAvatar = DtoMapUtils.str(dto, "userAvatar");
        review.authorAvatar = userAvatar;

        if (author != null) {
            review.authorUniversity = DtoMapUtils.str(author, "universityName");
            review.authorBadge = DtoMapUtils.str(author, "reviewerBadge");
        }

        review.rating = DtoMapUtils.floatVal(dto, "rating", 5.0f);
        review.tasteRating = optFloat(dto, "tasteRating");
        review.priceRating = optFloat(dto, "priceRating");
        review.spaceRating = optFloat(dto, "spaceRating");
        review.serviceRating = optFloat(dto, "serviceRating");

        Double spentDbl = DtoMapUtils.dblObj(dto, "spentAmount");
        if (spentDbl != null && spentDbl > 0) {
            review.spentAmount = Math.round(spentDbl);
        }

        // Extract clean dishes + fallback structured metadata from orderedItems
        List<String> rawOrdered = DtoMapUtils.strList(dto, "orderedItems");
        ReviewStructuredMeta.ParsedMeta parsedMeta = ReviewStructuredMeta.extractFromOrderedItems(rawOrdered);
        review.orderedItems = parsedMeta.getCleanDishes();

        Float apiPortion = optFloat(dto, "portionRating");
        Float apiHygiene = optFloat(dto, "hygieneRating");
        review.portionRating = apiPortion != null ? apiPortion : parsedMeta.getPortionRating();
        review.hygieneRating = apiHygiene != null ? apiHygiene : parsedMeta.getHygieneRating();

        String apiDiningMode = DtoMapUtils.str(dto, "diningMode");
        String apiVisitSlot = DtoMapUtils.str(dto, "visitTimeSlot");
        String apiVisitedAt = DtoMapUtils.str(dto, "visitedAt");
        review.diningMode = apiDiningMode != null ? apiDiningMode : parsedMeta.getDiningMode();
        review.visitTimeSlot = apiVisitSlot != null ? apiVisitSlot : parsedMeta.getVisitTimeSlot();
        review.visitedAt = apiVisitedAt != null ? apiVisitedAt : parsedMeta.getVisitedAt();

        review.title = DtoMapUtils.str(dto, "title");
        review.reviewText = DtoMapUtils.str(dto, "content");
        review.tag = DtoMapUtils.str(dto, "tags");
        review.likeCount = DtoMapUtils.intVal(dto, "likeCount", 0);
        review.commentCount = DtoMapUtils.intVal(dto, "commentCount", 0);
        review.saveCount = DtoMapUtils.intVal(dto, "saveCount", 0);
        review.shareCount = DtoMapUtils.intVal(dto, "shareCount", 0);
        review.helpfulCount = DtoMapUtils.intVal(dto, "helpfulCount", 0);
        review.setLiked(DtoMapUtils.boolVal(dto, "isLiked", false));
        review.setSaved(DtoMapUtils.boolVal(dto, "isSaved", false));
        review.isHelpful = DtoMapUtils.boolVal(dto, "isHelpful", false);
        review.isVerifiedCheckin = DtoMapUtils.boolVal(dto, "isVerifiedCheckin", false);
        review.reportCount = DtoMapUtils.intVal(dto, "reportCount", 0);
        review.isReportedByMe = DtoMapUtils.boolVal(dto, "isReportedByMe", false);
        review.ownerReply = DtoMapUtils.str(dto, "ownerReply");
        review.placeName = DtoMapUtils.str(dto, "placeName");
        review.placeAddress = DtoMapUtils.str(dto, "placeAddress");

        String createdAt = DtoMapUtils.str(dto, "createdAt");
        if (createdAt != null) {
            try {
                long ts = Instant.parse(createdAt).toEpochMilli();
                review.setTimestamp(ts);
                review.timestamp = ts;
            } catch (Exception ignored) {
                review.setTimestamp(System.currentTimeMillis());
            }
        }
        String updatedAt = DtoMapUtils.str(dto, "updatedAt");
        if (updatedAt != null) {
            try {
                long ts = Instant.parse(updatedAt).toEpochMilli();
                review.updatedAt = ts;
            } catch (Exception ignored) {}
        }
        String replyCreatedAt = DtoMapUtils.str(dto, "ownerReplyAt");
        if (replyCreatedAt == null) replyCreatedAt = DtoMapUtils.str(dto, "replyCreatedAt");
        if (replyCreatedAt == null) replyCreatedAt = DtoMapUtils.str(dto, "replyTimestamp");
        if (replyCreatedAt != null) {
            try {
                long ts = Instant.parse(replyCreatedAt).toEpochMilli();
                review.setReplyTimestamp(ts);
            } catch (Exception ignored) {}
        }

        List<String> imgUrls = DtoMapUtils.strList(dto, "mediaUrls");
        if (imgUrls.isEmpty()) {
            imgUrls = DtoMapUtils.strList(dto, "images");
        }
        if (!imgUrls.isEmpty()) {
            List<Image> images = new ArrayList<>();
            for (int i = 0; i < imgUrls.size(); i++) {
                String imgUrl = imgUrls.get(i);
                if (imgUrl != null && !imgUrl.isEmpty()) {
                    Image image = new Image();
                    image.imageId = "IMG_" + reviewId + "_" + i;
                    image.setImageValue(imgUrl);
                    image.source = Image.ImageSource.URL;
                    image.refId = reviewId;
                    image.sortOrder = i;
                    image.isPrimary = i == 0;
                    images.add(image);
                }
            }
            review.setImages(images);
        }

        // Trust score & badges (server value with client fallback)
        Integer apiTrustScore = DtoMapUtils.intObj(dto, "trustScore");
        String apiTrustLevel = DtoMapUtils.str(dto, "trustLevel");
        List<String> apiTrustBadges = DtoMapUtils.strList(dto, "trustBadges");
        ReviewStructuredMeta.TrustResult computedTrust = ReviewStructuredMeta.evaluateReviewTrust(review);

        review.trustScore = (apiTrustScore != null && apiTrustScore > 0) ? apiTrustScore : computedTrust.getScore();
        review.trustLevel = (apiTrustLevel != null && !apiTrustLevel.isBlank()) ? apiTrustLevel : computedTrust.getLevel();
        review.trustBadges = !apiTrustBadges.isEmpty() ? new ArrayList<>(apiTrustBadges) : computedTrust.getBadges();

        return review;
    }

    private static Float optFloat(Map<String, Object> dto, String key) {
        Double d = DtoMapUtils.dblObj(dto, key);
        if (d == null || d <= 0.0) return null;
        return d.floatValue();
    }

    public static List<Review> toDomainList(List<Map<String, Object>> dtos) {
        List<Review> list = new ArrayList<>();
        if (dtos == null) return list;
        for (Map<String, Object> dto : dtos) {
            Review r = toDomain(dto);
            if (r != null) list.add(r);
        }
        return list;
    }
}
